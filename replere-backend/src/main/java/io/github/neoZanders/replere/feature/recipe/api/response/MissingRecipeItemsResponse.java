package io.github.neoZanders.replere.feature.recipe.api.response;

import io.github.neoZanders.replere.feature.item.domain.Item;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record MissingRecipeItemsResponse(List<MissingRecipeItem> missingRecipeItems) {

  public record MissingRecipeItem(Item item, BigDecimal missingQuantity) {}

  public static MissingRecipeItemsResponse of(Map<Item, BigDecimal> missingQuantitiesByItem) {
    return new MissingRecipeItemsResponse(
        missingQuantitiesByItem.keySet().stream()
            .map(item -> new MissingRecipeItem(item, missingQuantitiesByItem.get(item)))
            .toList());
  }
}
