package io.github.neoZanders.stockit.feature.item.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum MeasurementUnit {
    GRAM(MeasurementType.MASS, "g", 1.0),
    KILOGRAM(MeasurementType.MASS, "kg", 1000.0),

    MILLILITER(MeasurementType.VOLUME, "ml", 1.0),
    DECILITER(MeasurementType.VOLUME, "dl",100.0),
    LITER(MeasurementType.VOLUME, "l",1000.0),

    PIECE(MeasurementType.COUNT, "pc",1.0);

    @Getter
    private final MeasurementType type;

    @Getter
    private final String abbreviation;
    private final double baseUnitMultiplier;

    public double toBaseUnit(double quantity) {
        return quantity * baseUnitMultiplier;
    }

    public double fromBaseUnit(double quantity) {
        return quantity / baseUnitMultiplier;
    }
}
