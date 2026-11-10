package io.github.neoZanders.replere.feature.pantry.persistence;

import io.github.neoZanders.replere.feature.pantry.domain.PantryItem;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PantryItemRepository extends JpaRepository<PantryItem, Long> {

  @Query(
      """
        SELECT pi
        FROM PantryItem pi
        JOIN FETCH pi.item
        WHERE pi.user.id = :userId
        """)
  Page<PantryItem> findAllByUserId(UUID userId, Pageable pageable);

  Optional<PantryItem> findByUserIdAndItemId(UUID userId, Long itemId);
}
