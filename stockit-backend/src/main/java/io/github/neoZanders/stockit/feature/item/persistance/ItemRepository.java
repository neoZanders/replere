package io.github.neoZanders.stockit.feature.item.persistance;

import io.github.neoZanders.stockit.feature.item.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
    boolean existsByNameIgnoreCase(String name);
}
