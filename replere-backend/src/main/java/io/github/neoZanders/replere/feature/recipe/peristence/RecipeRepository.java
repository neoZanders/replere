package io.github.neoZanders.replere.feature.recipe.peristence;

import io.github.neoZanders.replere.feature.recipe.domain.Recipe;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

  @Query("SELECT r.id as recipeId, r.name as name FROM Recipe r WHERE r.owner.id = :userId")
  Page<RecipeSummary> findSummaryByOwnerId(UUID userId, Pageable pageable);

  record RecipeSummary(Long recipeId, String name) {}

  Optional<Recipe> findByIdAndOwnerId(Long recipeId, UUID userId);

  void deleteByIdAndOwnerId(Long recipeId, UUID userId);

  List<Recipe> findByOwnerId(UUID userId);
}
