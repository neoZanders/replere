package io.github.neoZanders.replere.feature.pantry.domain;

import io.github.neoZanders.replere.feature.item.domain.Item;
import io.github.neoZanders.replere.feature.user.domain.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "pantry_items",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_pantry_items_user_item",
            columnNames = {"user_id", "item_id"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PantryItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "item_id", nullable = false)
  private Item item;

  @Column(nullable = false, precision = 12, scale = 3)
  private BigDecimal quantity;

  public static PantryItem of(User user, Item item, BigDecimal quantity) {
    PantryItem pantryItem = new PantryItem();
    pantryItem.user = user;
    pantryItem.item = item;
    pantryItem.quantity = quantity;
    return pantryItem;
  }

  public void adjustQuantity(BigDecimal adjustmentQuantity) {
    this.setQuantity(quantity.add(adjustmentQuantity));
  }
}
