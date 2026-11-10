package io.github.neoZanders.replere.feature.recipe.api.response;

import java.util.List;

public interface RecipeDetailsProjection {

  Long recipeId();

  String name();

  String description();

  int servings();

  List<RecipeItemResponse> recipeItems();
}
