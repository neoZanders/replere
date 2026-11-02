package io.github.neoZanders.replere.feature.pantry.domain;

import io.github.neoZanders.replere.common.error.Error;
import io.github.neoZanders.replere.common.error.ErrorCode;
import io.github.neoZanders.replere.common.result.Result;
import io.github.neoZanders.replere.common.result.TransactionalResult;
import io.github.neoZanders.replere.common.web.PageResponse;
import io.github.neoZanders.replere.feature.auth.security.currentuser.CurrentUser;
import io.github.neoZanders.replere.feature.item.domain.Item;
import io.github.neoZanders.replere.feature.item.domain.ItemService;
import io.github.neoZanders.replere.feature.item.domain.Measurement;
import io.github.neoZanders.replere.feature.item.domain.MeasurementDisplayService;
import io.github.neoZanders.replere.feature.pantry.api.request.CreatePantryItemRequest;
import io.github.neoZanders.replere.feature.pantry.api.request.SetPantryItemRequest;
import io.github.neoZanders.replere.feature.pantry.api.request.UpdatePantryItemRequest;
import io.github.neoZanders.replere.feature.pantry.api.response.PantryItemResponse;
import io.github.neoZanders.replere.feature.pantry.persistence.PantryItemRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PantryService {
  private final ItemService itemService;
  private final MeasurementDisplayService measurementDisplayService;
  private final PantryItemRepository pantryItemRepository;

  public Result<PageResponse<PantryItemResponse>> listPantry(
      CurrentUser currentUser, Pageable pageable) {
    return Result.ok(
        PageResponse.from(
            pantryItemRepository
                .findAllByUserId(currentUser.getUserId(), pageable)
                .map(
                    pantryItem ->
                        PantryItemResponse.from(
                            pantryItem,
                            measurementDisplayService.toDisplayMeasurement(
                                pantryItem.getQuantity(),
                                pantryItem.getItem().getMeasurementType())))));
  }

  @Transactional
  public TransactionalResult<PantryItemResponse> createPantryItem(
      CreatePantryItemRequest createPantryItemRequest, CurrentUser currentUser) {
    return itemService
        .ensureItem(createPantryItemRequest.itemName(), createPantryItemRequest.unit().type)
        .map(
            item ->
                upsertPantryItem(
                    item,
                    currentUser,
                    new Measurement(
                        createPantryItemRequest.quantity(), createPantryItemRequest.unit())))
        .map(
            pantryItem ->
                PantryItemResponse.from(
                    pantryItem,
                    new Measurement(
                        createPantryItemRequest.quantity(), createPantryItemRequest.unit())));
  }

  @Transactional
  public TransactionalResult<PantryItemResponse> setPantryItem(
      Long itemId, SetPantryItemRequest setPantryItemRequest, CurrentUser currentUser) {
    return TransactionalResult.from(
        itemService
            .getItem(itemId)
            .map(
                item ->
                    upsertPantryItem(
                        item,
                        currentUser,
                        new Measurement(
                            setPantryItemRequest.quantity(), setPantryItemRequest.unit())))
            .map(
                pantryItem ->
                    PantryItemResponse.from(
                        pantryItem,
                        new Measurement(
                            setPantryItemRequest.quantity(), setPantryItemRequest.unit()))));
  }

  private io.github.neoZanders.replere.feature.pantry.domain.PantryItem upsertPantryItem(
      Item item, CurrentUser currentUser, Measurement measurement) {
    return pantryItemRepository
        .findByUserIdAndItemId(currentUser.getUserId(), item.getId())
        .map(
            pantryItem -> {
              pantryItem.setQuantity(measurement.unit().toBaseUnit(measurement.quantity()));
              return pantryItem;
            })
        .orElseGet(
            () ->
                pantryItemRepository.save(
                    io.github.neoZanders.replere.feature.pantry.domain.PantryItem.of(
                        currentUser.getUser(),
                        item,
                        measurement.unit().toBaseUnit(measurement.quantity()))));
  }

  @Transactional
  public TransactionalResult<PantryItemResponse> updatePantryItemQuantity(
      Long itemId, UpdatePantryItemRequest updatePantryItemRequest, CurrentUser currentUser) {
    return pantryItemRepository
        .findByUserIdAndItemId(currentUser.getUserId(), itemId)
        .map(
            pantryItem -> {
              Measurement measurement =
                  new Measurement(
                      updatePantryItemRequest.quantity(), updatePantryItemRequest.unit());
              pantryItem.adjustQuantity(measurement.unit().toBaseUnit(measurement.quantity()));
              return TransactionalResult.ok(PantryItemResponse.from(pantryItem, measurement));
            })
        .orElse(TransactionalResult.error(Error.of(ErrorCode.PANTRY_ITEM_NOT_FOUND)));
  }

  @Transactional
  public TransactionalResult<Void> deletePantryItem(Long itemId, CurrentUser currentUser) {
    pantryItemRepository
        .findByUserIdAndItemId(currentUser.getUserId(), itemId)
        .ifPresent(pantryItemRepository::delete);
    return TransactionalResult.ok();
  }
}
