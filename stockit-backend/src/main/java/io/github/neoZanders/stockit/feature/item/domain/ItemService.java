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
  public TransactionalResult<Item> createItem(String name, MeasurementType measurementType) {
    if (itemRepository.existsByNameIgnoreCase(name)) {
      return TransactionalResult.error(Error.of(ErrorCode.ITEM_ALREADY_EXISTS));
    }

    return TransactionalResult.ok(Item.of(name, measurementType));
  }

  Result<Item> getItem(Long itemId) {
    return itemRepository
        .findById(itemId)
        .map(Result::ok)
        .orElse(Result.error(Error.of(ErrorCode.ITEM_NOT_FOUND)));
  }

  Result<Page<Item>> getItems(Pageable pageable) {
    return Result.ok(itemRepository.findAll(pageable));
  }
}
