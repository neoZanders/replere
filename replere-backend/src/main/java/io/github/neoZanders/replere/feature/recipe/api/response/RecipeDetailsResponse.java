package io.github.neoZanders.replere.feature.recipe.api.response;

import java.util.List;

public record RecipeDetailsResponse(
    Long recipeId,
    String name,
    String description,
    int servings,
    List<RecipeItemResponse> recipeItems) {

  public static RecipeDetailsResponse of(RecipeDetailsProjection projection) {
    return new RecipeDetailsResponse(
        projection.recipeId(),
        projection.name(),
        projection.description(),
        projection.servings(),
        projection.recipeItems());
  }
}
