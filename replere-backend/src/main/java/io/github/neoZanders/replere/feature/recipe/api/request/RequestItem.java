package io.github.neoZanders.replere.feature.recipe.api.request;

import io.github.neoZanders.replere.feature.item.domain.MeasurementUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record RequestItem(
    @NotNull Long itemId,
    @NotNull @DecimalMin(value = "0.0", inclusive = false) @Digits(integer = 9, fraction = 3) BigDecimal quantity,
    @NotNull MeasurementUnit unit) {}
