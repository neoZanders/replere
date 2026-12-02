package io.github.neoZanders.replere.feature.recipe.domain;

import static io.github.neoZanders.replere.common.result.Result.error;
import static io.github.neoZanders.replere.feature.item.domain.MeasurementType.COUNT;

import io.github.neoZanders.replere.common.error.Error;
import io.github.neoZanders.replere.common.error.ErrorCode;
import io.github.neoZanders.replere.common.result.Result;
import io.github.neoZanders.replere.common.result.TransactionalResult;
import io.github.neoZanders.replere.common.web.PageResponse;
import io.github.neoZanders.replere.feature.auth.security.currentuser.CurrentUser;
import io.github.neoZanders.replere.feature.item.domain.Item;
import io.github.neoZanders.replere.feature.item.domain.MeasurementDisplayService;
import io.github.neoZanders.replere.feature.item.domain.MeasurementUnit;
import io.github.neoZanders.replere.feature.item.persistence.ItemRepository;
import io.github.neoZanders.replere.feature.pantry.domain.PantryItem;
import io.github.neoZanders.replere.feature.pantry.persistence.PantryItemRepository;
import io.github.neoZanders.replere.feature.recipe.api.request.CreateRecipeRequest;
import io.github.neoZanders.replere.feature.recipe.api.request.RequestItem;
import io.github.neoZanders.replere.feature.recipe.api.request.UpdateRecipeRequest;
import io.github.neoZanders.replere.feature.recipe.api.response.*;
import io.github.neoZanders.replere.feature.recipe.peristence.RecipeItemRepository;
import io.github.neoZanders.replere.feature.recipe.peristence.RecipeRepository;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecipeService {

  private final ItemRepository itemRepository;

  private final MeasurementDisplayService measurementDisplayService;

  private final PantryItemRepository pantryItemRepository;

  private final RecipeItemRepository recipeItemRepository;

  private final RecipeRepository recipeRepository;

  public Result<PageResponse<RecipeSummaryResponse>> listRecipes(
      CurrentUser currentUser, Pageable pageable) {
    return Result.ok(
        PageResponse.from(
            recipeRepository
                .findSummaryByOwnerId(currentUser.getUserId(), pageable)
                .map(
                    recipeSummary ->
                        RecipeSummaryResponse.of(recipeSummary.recipeId(), recipeSummary.name()))));
  }

  @Transactional(readOnly = true)
  public Result<RecipeDetailsResponse> getRecipeDetails(Long recipeId, CurrentUser currentUser) {
    return Result.fromOptional(
            recipeRepository.findByIdAndOwnerId(recipeId, currentUser.getUserId()),
            Error.of(ErrorCode.RECIPE_NOT_FOUND))
        .map(this::toProjection)
        .map(RecipeDetailsResponse::of);
  }

  @Transactional
  public TransactionalResult<RecipeDetailsResponse> createRecipe(
      CreateRecipeRequest request, CurrentUser currentUser) {
    return TransactionalResult.from(
        validateNoDuplicateItems(request.items())
            .flatMap(
                ignored -> {
                  Recipe recipe =
                      recipeRepository.save(
                          Recipe.of(
                              currentUser.getUser(),
                              request.name(),
                              request.description(),
                              request.servings()));
                  return Result.collect(
                          request.items().stream()
                              .map(
                                  itemInput ->
                                      upsertRecipeItem(
                                          recipe,
                                          itemInput.itemId(),
                                          itemInput.quantity(),
                                          itemInput.unit())))
                      .map(recipeItems -> toProjection(recipe, recipeItems))
                      .map(RecipeDetailsResponse::of);
                }));
  }

  @Transactional
  public TransactionalResult<RecipeDetailsResponse> updateRecipe(
      Long recipeId, UpdateRecipeRequest request, CurrentUser currentUser) {
    return TransactionalResult.from(
        Result.fromOptional(
                recipeRepository.findByIdAndOwnerId(recipeId, currentUser.getUserId()),
                Error.of(ErrorCode.RECIPE_NOT_FOUND))
            .flatMap(
                recipe -> {
                  Optional.ofNullable(request.name()).ifPresent(recipe::setName);
                  Optional.ofNullable(request.description()).ifPresent(recipe::setDescription);
                  Optional.ofNullable(request.servings()).ifPresent(recipe::setServings);
                  if (request.items() == null) {
                    return Result.ok(toProjection(recipe)).map(RecipeDetailsResponse::of);
                  }
                  Result<Void> validation = validateNoDuplicateItems(request.items());
                  if (validation.isError()) {
                    return Result.error(validation.getErrors());
                  }
                  Set<Long> incomingItemIds =
                      request.items().stream().map(RequestItem::itemId).collect(Collectors.toSet());
                  recipe.getItems().removeIf(ri -> !incomingItemIds.contains(ri.getItem().getId()));
                  return Result.collect(
                          request.items().stream()
                              .map(
                                  item ->
                                      upsertRecipeItem(
                                          recipe, item.itemId(), item.quantity(), item.unit())))
                      .map(recipeItems -> toProjection(recipe, recipeItems))
                      .map(RecipeDetailsResponse::of);
                }));
  }

  private Result<Void> validateNoDuplicateItems(List<RequestItem> items) {
    Set<Long> seen = new HashSet<>();
    for (RequestItem item : items) {
      if (!seen.add(item.itemId())) {
        return error(
            Error.of(
                ErrorCode.DUPLICATE_ITEM,
                "Duplicate itemId in request: " + item.itemId(),
                "items"));
      }
    }
    return Result.ok();
  }

  private Result<RecipeItem> upsertRecipeItem(
      Recipe recipe, Long itemId, BigDecimal quantity, MeasurementUnit unit) {
    return Result.fromOptional(
            itemRepository.findById(itemId),
            Error.of(ErrorCode.ITEM_NOT_FOUND, "itemId=" + itemId, "items"))
        .flatMap(item -> validateAndUpsert(recipe, item, quantity, unit));
  }

  private Result<RecipeItem> validateAndUpsert(
      Recipe recipe, Item item, BigDecimal quantity, MeasurementUnit unit) {
    if (!unit.isCompatibleWith(item.getMeasurementType())) {
      return error(
          Error.of(
              ErrorCode.INVALID_MEASUREMENT,
              "Measurement unit is incompatible with measurement type of item",
              "unit"));
    }
    if (item.getMeasurementType() == COUNT && quantity.stripTrailingZeros().scale() > 0) {
      return error(
          Error.of(ErrorCode.INVALID_COUNT_QUANTITY, "itemId=" + item.getId(), "quantity"));
    }
    BigDecimal canonical = unit.toBaseUnit(quantity);
    return Result.ok(
        recipeItemRepository
            .findByItemIdAndRecipe(item.getId(), recipe)
            .map(
                existing -> {
                  existing.setQuantity(canonical);
                  return existing;
                })
            .orElseGet(() -> recipeItemRepository.save(RecipeItem.of(recipe, item, canonical))));
  }

  private RecipeDetailsProjection toProjection(Recipe recipe) {
    return toProjection(recipe, recipe.getItems());
  }

  private RecipeDetailsProjection toProjection(Recipe recipe, List<RecipeItem> recipeItems) {
    return new RecipeDetailsProjection() {

      @Override
      public Long recipeId() {
        return recipe.getId();
      }

      @Override
      public String name() {
        return recipe.getName();
      }

      @Override
      public String description() {
        return recipe.getDescription();
      }

      @Override
      public int servings() {
        return recipe.getServings();
      }

      @Override
      public List<RecipeItemResponse> recipeItems() {
        return recipeItems.stream()
            .map(
                recipeItem ->
                    RecipeItemResponse.of(
                        recipeItem,
                        measurementDisplayService.toDisplayMeasurement(
                            recipeItem.getQuantity(), recipeItem.getItem().getMeasurementType())))
            .toList();
      }
    };
  }

  @Transactional
  public TransactionalResult<Void> deleteRecipe(Long recipeId, CurrentUser currentUser) {
    recipeRepository.deleteByIdAndOwnerId(recipeId, currentUser.getUserId());
    return TransactionalResult.ok();
  }

  public Result<AvailableRecipesResponse> getAvailableRecipes(CurrentUser currentUser) {
    Map<Item, BigDecimal> pantryItemQuantitiesByItem = new HashMap<>();
    return Result.ok(
            recipeRepository.findByOwnerId(currentUser.getUserId()).stream()
                .filter(
                    recipe -> {
                      for (RecipeItem recipeItem : recipe.getItems()) {
                        if (pantryItemQuantitiesByItem
                                .computeIfAbsent(
                                    recipeItem.getItem(),
                                    item ->
                                        pantryItemRepository
                                            .findByUserIdAndItemId(
                                                currentUser.getUserId(), item.getId())
                                            .map(PantryItem::getQuantity)
                                            .orElse(BigDecimal.ZERO))
                                .compareTo(recipeItem.getQuantity())
                            < 0) {
                          return false;
                        }
                      }
                      return true;
                    })
                .toList())
        .map(AvailableRecipesResponse::of);
  }

  public Result<MissingRecipeItemsResponse> getMissingRecipeItems(
      Long recipeId, CurrentUser currentUser) {
    return Result.fromOptional(
            recipeRepository.findByIdAndOwnerId(recipeId, currentUser.getUserId()),
            Error.of(ErrorCode.RECIPE_NOT_FOUND))
        .map(
            recipe -> {
              Map<Item, BigDecimal> missingQuantitiesByItem = new HashMap<>();
              recipe
                  .getItems()
                  .forEach(
                      recipeItem ->
                          pantryItemRepository
                              .findByUserIdAndItemId(
                                  currentUser.getUserId(), recipeItem.getItem().getId())
                              .ifPresentOrElse(
                                  pantryItem ->
                                      missingQuantitiesByItem.put(
                                          recipeItem.getItem(),
                                          recipeItem
                                              .getQuantity()
                                              .subtract(pantryItem.getQuantity())
                                              .max(BigDecimal.ZERO)),
                                  () ->
                                      missingQuantitiesByItem.put(
                                          recipeItem.getItem(), recipeItem.getQuantity())));
              return MissingRecipeItemsResponse.of(missingQuantitiesByItem);
            });
  }
}
