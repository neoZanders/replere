package io.github.neoZanders.replere.feature.item.domain;

import java.math.BigDecimal;

public record Measurement(BigDecimal quantity, MeasurementUnit unit) {}
