package io.github.neoZanders.replere.feature.pantry.api.response;

import io.github.neoZanders.replere.feature.item.domain.Measurement;
import io.github.neoZanders.replere.feature.item.domain.MeasurementUnit;
import io.github.neoZanders.replere.feature.pantry.domain.PantryItem;
import java.math.BigDecimal;

public record PantryItemResponse(
    Long pantryItemId, Long itemId, String itemName, BigDecimal quantity, MeasurementUnit unit) {

  public static PantryItemResponse from(PantryItem pantryItem, Measurement measurement) {
    return new PantryItemResponse(
        pantryItem.getId(),
        pantryItem.getItem().getId(),
        pantryItem.getItem().getName(),
        measurement.quantity(),
        measurement.unit());
  }
}
