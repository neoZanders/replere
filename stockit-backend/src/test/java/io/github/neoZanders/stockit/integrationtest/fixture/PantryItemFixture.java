package io.github.neoZanders.stockit.integrationtest.fixture;

import io.github.neoZanders.stockit.feature.item.domain.Item;
import io.github.neoZanders.stockit.feature.pantry.domain.PantryItem;
import io.github.neoZanders.stockit.feature.pantry.persistence.PantryItemRepository;
import io.github.neoZanders.stockit.feature.user.domain.User;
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
