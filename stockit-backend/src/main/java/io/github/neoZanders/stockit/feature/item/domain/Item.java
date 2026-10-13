package io.github.neoZanders.stockit.feature.item.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "items")
@Getter
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Item {

    @Id
    @Column
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, updatable = false, insertable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "measurement_type")
    private MeasurementType measurementType;

    public static Item of(String name, MeasurementType measurementType) {
        Item item = new Item();
        item.name = name;
        item.measurementType = measurementType;
        return item;
    }
}
