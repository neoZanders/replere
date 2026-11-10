package io.github.neoZanders.replere.feature.recipe.peristence;

import io.github.neoZanders.replere.feature.recipe.domain.Recipe;
import io.github.neoZanders.replere.feature.recipe.domain.RecipeItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeItemRepository extends JpaRepository<RecipeItem, Long> {

  Optional<RecipeItem> findByItemIdAndRecipe(Long itemId, Recipe recipe);
}
