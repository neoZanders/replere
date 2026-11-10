package io.github.neoZanders.replere.feature.item.persistence;

import io.github.neoZanders.replere.feature.item.domain.Item;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {

  Optional<Item> findByNameIgnoreCase(String name);
}
