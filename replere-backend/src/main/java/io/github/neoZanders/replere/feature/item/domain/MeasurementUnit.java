package io.github.neoZanders.replere.feature.item.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum MeasurementUnit {
  GRAM(MeasurementType.MASS, new BigDecimal("1")),
  KILOGRAM(MeasurementType.MASS, new BigDecimal("1000")),
  MILLILITER(MeasurementType.VOLUME, new BigDecimal("1")),
  DECILITER(MeasurementType.VOLUME, new BigDecimal("100")),
  LITER(MeasurementType.VOLUME, new BigDecimal("1000")),
  PIECE(MeasurementType.COUNT, new BigDecimal("1"));

  public final MeasurementType type;

  private final BigDecimal baseUnitMultiplier;

  public BigDecimal toBaseUnit(BigDecimal quantity) {
    return quantity.multiply(baseUnitMultiplier);
  }

  public BigDecimal fromBaseUnit(BigDecimal quantity) {
    return quantity.divide(baseUnitMultiplier, 3, RoundingMode.HALF_UP);
  }

  public boolean isCompatibleWith(MeasurementType measurementType) {
    return this.type == measurementType;
  }
}
