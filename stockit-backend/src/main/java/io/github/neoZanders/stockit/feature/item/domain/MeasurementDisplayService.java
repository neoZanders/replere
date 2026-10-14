package io.github.neoZanders.stockit.feature.item.domain;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class MeasurementDisplayService {

  public Measurement toDisplayMeasurement(BigDecimal baseQuantity, MeasurementType type) {

    return switch (type) {
      case VOLUME -> displayVolume(baseQuantity);
      case MASS -> displayMass(baseQuantity);
      case COUNT -> new Measurement(baseQuantity, MeasurementUnit.PIECE);
    };
  }

  private Measurement displayVolume(BigDecimal milliliters) {

    if (milliliters.compareTo(new BigDecimal("1000")) >= 0) {
      return new Measurement(
          MeasurementUnit.LITER.fromBaseUnit(milliliters), MeasurementUnit.LITER);
    }

    if (milliliters.compareTo(new BigDecimal("100")) >= 0) {
      return new Measurement(
          MeasurementUnit.DECILITER.fromBaseUnit(milliliters), MeasurementUnit.DECILITER);
    }

    return new Measurement(milliliters, MeasurementUnit.MILLILITER);
  }

  private Measurement displayMass(BigDecimal grams) {

    if (grams.compareTo(new BigDecimal("1000")) >= 0) {
      return new Measurement(
          MeasurementUnit.KILOGRAM.fromBaseUnit(grams), MeasurementUnit.KILOGRAM);
    }

    return new Measurement(grams, MeasurementUnit.GRAM);
  }
}
