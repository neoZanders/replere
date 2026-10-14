package io.github.neoZanders.stockit.feature.item.domain;

import java.math.BigDecimal;

public record Measurement(BigDecimal quantity, MeasurementUnit unit) {}
