package io.github.neoZanders.replere.feature.item.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum MeasurementUnit {
  GRAM(io.github.neoZanders.replere.feature.item.domain.MeasurementType.MASS, new BigDecimal("1")),

  KILOGRAM(
      io.github.neoZanders.replere.feature.item.domain.MeasurementType.MASS,
      new BigDecimal("1000")),

  MILLILITER(
      io.github.neoZanders.replere.feature.item.domain.MeasurementType.VOLUME, new BigDecimal("1")),

  DECILITER(
      io.github.neoZanders.replere.feature.item.domain.MeasurementType.VOLUME,
      new BigDecimal("100")),

  LITER(
      io.github.neoZanders.replere.feature.item.domain.MeasurementType.VOLUME,
      new BigDecimal("1000")),

  PIECE(
      io.github.neoZanders.replere.feature.item.domain.MeasurementType.COUNT, new BigDecimal("1"));

  public final io.github.neoZanders.replere.feature.item.domain.MeasurementType type;
  private final BigDecimal baseUnitMultiplier;

  public BigDecimal toBaseUnit(BigDecimal quantity) {
    return quantity.multiply(baseUnitMultiplier);
  }

  public BigDecimal fromBaseUnit(BigDecimal quantity) {
    return quantity.divide(baseUnitMultiplier, 3, RoundingMode.HALF_UP);
  }
}
