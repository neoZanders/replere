package io.github.neoZanders.replere.feature.recipe.api;

import io.github.neoZanders.replere.common.web.ErrorMapper;
import io.github.neoZanders.replere.common.web.HttpResponse;
import io.github.neoZanders.replere.common.web.PageResponse;
import io.github.neoZanders.replere.feature.auth.security.currentuser.CurrentUser;
import io.github.neoZanders.replere.feature.recipe.api.request.CreateRecipeRequest;
import io.github.neoZanders.replere.feature.recipe.api.request.UpdateRecipeRequest;
import io.github.neoZanders.replere.feature.recipe.api.response.AvailableRecipesResponse;
import io.github.neoZanders.replere.feature.recipe.api.response.MissingRecipeItemsResponse;
import io.github.neoZanders.replere.feature.recipe.api.response.RecipeDetailsResponse;
import io.github.neoZanders.replere.feature.recipe.api.response.RecipeSummaryResponse;
import io.github.neoZanders.replere.feature.recipe.domain.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

  private final RecipeService recipeService;

  @GetMapping
  public HttpResponse<PageResponse<RecipeSummaryResponse>> listRecipes(
      CurrentUser currentUser, Pageable pageable, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(recipeService.listRecipes(currentUser, pageable), errorMapper);
  }

  @GetMapping("/{recipe-id}")
  public HttpResponse<RecipeDetailsResponse> getRecipeDetails(
      @PathVariable("recipe-id") Long recipeId, CurrentUser currentUser, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        recipeService.getRecipeDetails(recipeId, currentUser), errorMapper);
  }

  @PostMapping
  public HttpResponse<RecipeDetailsResponse> createRecipe(
      @RequestBody CreateRecipeRequest request, CurrentUser currentUser, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(recipeService.createRecipe(request, currentUser), errorMapper);
  }

  @PatchMapping("/{recipe-id}")
  public HttpResponse<RecipeDetailsResponse> updateRecipe(
      @PathVariable("recipe-id") Long recipeId,
      @RequestBody UpdateRecipeRequest request,
      CurrentUser currentUser,
      ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        recipeService.updateRecipe(recipeId, request, currentUser), errorMapper);
  }

  @DeleteMapping("/{recipe-id}")
  public HttpResponse<Void> deleteRecipe(
      @PathVariable("recipe-id") Long recipeId, CurrentUser currentUser, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(recipeService.deleteRecipe(recipeId, currentUser), errorMapper);
  }

  @GetMapping("/available")
  public HttpResponse<AvailableRecipesResponse> listAvailableRecipes(
      CurrentUser currentUser, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(recipeService.getAvailableRecipes(currentUser), errorMapper);
  }

  @GetMapping("/{recipe-id}/missing-ingredients")
  public HttpResponse<MissingRecipeItemsResponse> getMissingRecipeItems(
      @PathVariable("recipe-id") Long recipeId, CurrentUser currentUser, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        recipeService.getMissingRecipeItems(recipeId, currentUser), errorMapper);
  }
}
