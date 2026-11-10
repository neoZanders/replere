package io.github.neoZanders.replere.integrationtest.fixture;

import io.github.neoZanders.replere.feature.item.domain.Item;
import io.github.neoZanders.replere.feature.recipe.domain.Recipe;
import io.github.neoZanders.replere.feature.recipe.domain.RecipeItem;
import io.github.neoZanders.replere.feature.recipe.peristence.RecipeItemRepository;
import io.github.neoZanders.replere.feature.recipe.peristence.RecipeRepository;
import io.github.neoZanders.replere.feature.user.domain.User;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RecipeFixture {

  private final RecipeRepository recipeRepository;

  private final RecipeItemRepository recipeItemRepository;

  public Recipe create(User owner) {
    return create(owner, "Recipe-" + UUID.randomUUID(), 2);
  }

  public Recipe create(User owner, String name, int servings) {
    return create(owner, name, null, servings);
  }

  public Recipe create(User owner, String name, String description, int servings) {
    return recipeRepository.saveAndFlush(Recipe.of(owner, name, description, servings));
  }

  public RecipeItem addItem(Recipe recipe, Item item, BigDecimal canonicalQuantity) {
    return recipeItemRepository.saveAndFlush(RecipeItem.of(recipe, item, canonicalQuantity));
  }
}
