package io.github.neoZanders.replere.feature.recipe.api.response;

import io.github.neoZanders.replere.feature.item.domain.Measurement;
import io.github.neoZanders.replere.feature.item.domain.MeasurementUnit;
import io.github.neoZanders.replere.feature.recipe.domain.RecipeItem;
import java.math.BigDecimal;

public record RecipeItemResponse(
    Long itemId, String itemName, BigDecimal quantity, MeasurementUnit unit) {

  public static RecipeItemResponse of(RecipeItem recipeItem, Measurement measurement) {
    return new RecipeItemResponse(
        recipeItem.getItem().getId(),
        recipeItem.getItem().getName(),
        measurement.quantity(),
        measurement.unit());
  }
}
