package io.github.neoZanders.replere.feature.recipe.api.response;

public record RecipeSummaryResponse(Long recipeId, String name) {

  public static RecipeSummaryResponse of(Long recipeId, String name) {
    return new RecipeSummaryResponse(recipeId, name);
  }
}
