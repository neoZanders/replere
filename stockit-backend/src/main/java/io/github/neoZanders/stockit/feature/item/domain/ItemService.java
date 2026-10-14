package io.github.neoZanders.stockit.feature.item.domain;

import io.github.neoZanders.stockit.common.error.Error;
import io.github.neoZanders.stockit.common.error.ErrorCode;
import io.github.neoZanders.stockit.common.result.Result;
import io.github.neoZanders.stockit.common.result.TransactionalResult;
import io.github.neoZanders.stockit.feature.item.persistence.ItemRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ItemService {

  private final ItemRepository itemRepository;

  @Transactional
  public TransactionalResult<Item> ensureItem(String name, MeasurementType measurementType) {
    var maybeItem = itemRepository.findByNameIgnoreCase(name);
    if (maybeItem.isPresent()) {
      Item item = maybeItem.get();

      return item.getMeasurementType().equals(measurementType)
          ? TransactionalResult.ok(item)
          : TransactionalResult.rollbackFor(Error.of(ErrorCode.CONFLICTING_MEASUREMENT_TYPES));
    }

    return TransactionalResult.ok(itemRepository.save(Item.of(name, measurementType)));
  }

  public Result<Item> getItem(Long itemId) {
    return itemRepository
        .findById(itemId)
        .map(Result::ok)
        .orElse(Result.error(Error.of(ErrorCode.ITEM_NOT_FOUND)));
  }

  public Result<Page<Item>> getItems(Pageable pageable) {
    return Result.ok(itemRepository.findAll(pageable));
  }
}
