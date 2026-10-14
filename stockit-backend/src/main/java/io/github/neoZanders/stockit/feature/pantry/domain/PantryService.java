package io.github.neoZanders.stockit.feature.pantry.domain;

import io.github.neoZanders.stockit.common.result.Result;
import io.github.neoZanders.stockit.common.web.PageResponse;
import io.github.neoZanders.stockit.feature.auth.security.currentuser.CurrentUser;
import io.github.neoZanders.stockit.feature.item.domain.Item;
import io.github.neoZanders.stockit.feature.item.domain.ItemService;
import io.github.neoZanders.stockit.feature.item.domain.Measurement;
import io.github.neoZanders.stockit.feature.item.domain.MeasurementDisplayService;
import io.github.neoZanders.stockit.feature.pantry.api.request.CreatePantryItemRequest;
import io.github.neoZanders.stockit.feature.pantry.api.request.SetPantryItemRequest;
import io.github.neoZanders.stockit.feature.pantry.api.response.PantryItemResponse;
import io.github.neoZanders.stockit.feature.pantry.persistence.PantryItemRepository;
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

  public Result<PantryItemResponse> createPantryItem(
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

  public Result<PantryItemResponse> setPantryItem(
      Long itemId, SetPantryItemRequest setPantryItemRequest, CurrentUser currentUser) {
    return itemService
        .getItem(itemId)
        .map(
            item ->
                upsertPantryItem(
                    item,
                    currentUser,
                    new Measurement(setPantryItemRequest.quantity(), setPantryItemRequest.unit())))
        .map(
            pantryItem ->
                PantryItemResponse.from(
                    pantryItem,
                    new Measurement(setPantryItemRequest.quantity(), setPantryItemRequest.unit())));
  }

  private PantryItem upsertPantryItem(Item item, CurrentUser currentUser, Measurement measurement) {
    return pantryItemRepository
        .findByUserIdAndItem(currentUser.getUserId(), item)
        .map(
            pantryItem -> {
              pantryItem.setQuantity(measurement.unit().toBaseUnit(measurement.quantity()));
              return pantryItem;
            })
        .orElseGet(
            () ->
                pantryItemRepository.save(
                    PantryItem.of(
                        currentUser.getUser(),
                        item,
                        measurement.unit().toBaseUnit(measurement.quantity()))));
  }
}
