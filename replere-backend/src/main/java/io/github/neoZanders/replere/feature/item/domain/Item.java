package io.github.neoZanders.replere.feature.item.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Item {

  @Id
  @Column
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, updatable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(name = "measurement_type")
  private io.github.neoZanders.replere.feature.item.domain.MeasurementType measurementType;

  public static Item of(
      String name,
      io.github.neoZanders.replere.feature.item.domain.MeasurementType measurementType) {
    Item item = new Item();
    item.name = name;
    item.measurementType = measurementType;
    return item;
  }
}
