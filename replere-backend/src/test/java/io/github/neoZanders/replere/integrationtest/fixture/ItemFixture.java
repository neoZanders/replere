package io.github.neoZanders.replere.integrationtest.fixture;

import io.github.neoZanders.replere.feature.item.domain.Item;
import io.github.neoZanders.replere.feature.item.domain.MeasurementType;
import io.github.neoZanders.replere.feature.item.persistence.ItemRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ItemFixture {

  private final ItemRepository itemRepository;

  public Item create() {
    return create("RequestItem-" + UUID.randomUUID(), MeasurementType.COUNT);
  }

  public Item create(String name) {
    return create(name, MeasurementType.COUNT);
  }

  public Item create(String name, MeasurementType measurementType) {
    Item item = Item.of(name, measurementType);
    return itemRepository.saveAndFlush(item);
  }
}
