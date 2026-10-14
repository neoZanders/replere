package io.github.neoZanders.stockit.feature.pantry.api.response;

import io.github.neoZanders.stockit.feature.item.domain.Measurement;
import io.github.neoZanders.stockit.feature.pantry.domain.PantryItem;

public record PantryItemResponse(
    Long pantryItemId, Long itemId, String itemName, Measurement measurement) {

  public static PantryItemResponse from(PantryItem pantryItem, Measurement measurement) {
    return new PantryItemResponse(
        pantryItem.getId(),
        pantryItem.getItem().getId(),
        pantryItem.getItem().getName(),
        measurement);
  }
}
