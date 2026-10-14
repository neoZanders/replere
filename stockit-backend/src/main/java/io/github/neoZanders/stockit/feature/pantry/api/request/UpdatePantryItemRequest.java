package io.github.neoZanders.stockit.feature.pantry.api.request;

import io.github.neoZanders.stockit.feature.item.domain.MeasurementUnit;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record UpdatePantryItemRequest(
    @NotNull BigDecimal quantity, @NotNull MeasurementUnit unit) {}
