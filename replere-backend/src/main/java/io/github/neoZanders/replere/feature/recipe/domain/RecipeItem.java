package io.github.neoZanders.replere.feature.recipe.domain;

import io.github.neoZanders.replere.feature.item.domain.Item;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "recipe_items",
    uniqueConstraints =
        @UniqueConstraint(
            name = "uq_recipe_items_recipe_item",
            columnNames = {"recipe_id", "item_id"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecipeItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "recipe_id", nullable = false)
  private Recipe recipe;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "item_id", nullable = false)
  private Item item;

  @Column(nullable = false, precision = 12, scale = 3)
  private BigDecimal quantity;

  public static RecipeItem of(Recipe recipe, Item item, BigDecimal baseQuantity) {
    RecipeItem recipeItem = new RecipeItem();
    recipeItem.recipe = recipe;
    recipeItem.item = item;
    recipeItem.quantity = baseQuantity;
    return recipeItem;
  }
}
