package io.github.neoZanders.replere.feature.pantry.api.request;

import io.github.neoZanders.replere.feature.item.domain.MeasurementUnit;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record SetPantryItemRequest(
    @NotNull @PositiveOrZero BigDecimal quantity, @NotNull MeasurementUnit unit) {}
