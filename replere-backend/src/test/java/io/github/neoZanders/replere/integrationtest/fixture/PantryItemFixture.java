package io.github.neoZanders.replere.integrationtest.fixture;

import io.github.neoZanders.replere.feature.item.domain.Item;
import io.github.neoZanders.replere.feature.pantry.domain.PantryItem;
import io.github.neoZanders.replere.feature.pantry.persistence.PantryItemRepository;
import io.github.neoZanders.replere.feature.user.domain.User;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PantryItemFixture {

  private final PantryItemRepository pantryItemRepository;

  public PantryItem create(User user, Item item) {

    return create(user, item, new BigDecimal("1"));
  }

  public PantryItem create(User user, Item item, BigDecimal baseQuantity) {

    PantryItem pantryItem = PantryItem.of(user, item, baseQuantity);

    return pantryItemRepository.saveAndFlush(pantryItem);
  }
}
