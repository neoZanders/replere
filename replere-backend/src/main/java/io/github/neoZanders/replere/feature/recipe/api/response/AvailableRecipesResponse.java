package io.github.neoZanders.replere.feature.recipe.api.response;

import io.github.neoZanders.replere.feature.recipe.domain.Recipe;
import java.util.List;

public record AvailableRecipesResponse(List<RecipeSummaryResponse> recipeSummaryResponses) {

  public static AvailableRecipesResponse of(List<Recipe> availableRecipes) {
    return new AvailableRecipesResponse(
        availableRecipes.stream()
            .map(
                availableRecipe ->
                    RecipeSummaryResponse.of(availableRecipe.getId(), availableRecipe.getName()))
            .toList());
  }
}
