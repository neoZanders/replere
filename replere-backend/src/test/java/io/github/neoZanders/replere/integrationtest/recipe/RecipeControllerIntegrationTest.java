package io.github.neoZanders.replere.integrationtest.recipe;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

import io.github.neoZanders.replere.feature.item.domain.Item;
import io.github.neoZanders.replere.feature.item.domain.MeasurementType;
import io.github.neoZanders.replere.feature.item.domain.MeasurementUnit;
import io.github.neoZanders.replere.feature.recipe.domain.Recipe;
import io.github.neoZanders.replere.feature.recipe.domain.RecipeItem;
import io.github.neoZanders.replere.feature.recipe.peristence.RecipeItemRepository;
import io.github.neoZanders.replere.feature.recipe.peristence.RecipeRepository;
import io.github.neoZanders.replere.feature.user.domain.User;
import io.github.neoZanders.replere.integrationtest.IntegrationTestBase;
import io.github.neoZanders.replere.integrationtest.fixture.ItemFixture;
import io.github.neoZanders.replere.integrationtest.fixture.RecipeFixture;
import io.github.neoZanders.replere.integrationtest.fixture.UserFixture;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class RecipeControllerIntegrationTest extends IntegrationTestBase {

  @Autowired private UserFixture userFixture;

  @Autowired private ItemFixture itemFixture;

  @Autowired private RecipeFixture recipeFixture;

  @Autowired private RecipeRepository recipeRepository;

  @Autowired private RecipeItemRepository recipeItemRepository;

  @Test
  void testListRecipes__empty__returnsEmptyPage() {
    User user = userFixture.create();
    asUser(user)
        .get("/recipes")
        .then()
        .assertSuccess()
        .body("content", hasSize(0))
        .body("totalElements", equalTo(0));
  }

  @Test
  void testListRecipes__userHasRecipes__returnsOnlyUsersRecipes() {
    User user = userFixture.create();
    recipeFixture.create(user, "Pasta", 2);
    recipeFixture.create(user, "Pizza", 4);
    asUser(user)
        .get("/recipes")
        .then()
        .assertSuccess()
        .body("content", hasSize(2))
        .body("content.name", containsInAnyOrder("Pasta", "Pizza"));
  }

  @Test
  void testListRecipes__otherUserHasRecipes__doesNotReturnThem() {
    User user = userFixture.create();
    User otherUser = userFixture.create();
    recipeFixture.create(otherUser, "Secret Recipe", 2);
    asUser(user)
        .get("/recipes")
        .then()
        .assertSuccess()
        .body("content", hasSize(0))
        .body("totalElements", equalTo(0));
  }

  @Test
  void testListRecipes__pagination__returnsPaged() {
    User user = userFixture.create();
    recipeFixture.create(user);
    recipeFixture.create(user);
    asUser(user)
        .queryParam("page", 0)
        .queryParam("size", 1)
        .get("/recipes")
        .then()
        .assertSuccess()
        .body("content", hasSize(1))
        .body("size", equalTo(1))
        .body("totalElements", equalTo(2))
        .body("totalPages", equalTo(2));
  }

  @Test
  void testListRecipes__unauthenticated__returnsUnauthorized() {
    asGuest().get("/recipes").then().assertUnauthorized();
  }

  @Test
  void testGetRecipeDetails__existingRecipe__returnsDetailsWithItems() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Recipe recipe = recipeFixture.create(user, "Bread", "Simple bread", 2);
    recipeFixture.addItem(recipe, flour, new BigDecimal("500"));
    asUser(user)
        .get("/recipes/{id}", recipe.getId())
        .then()
        .assertSuccess()
        .body("recipeId", equalTo(recipe.getId().intValue()))
        .body("name", equalTo("Bread"))
        .body("description", equalTo("Simple bread"))
        .body("servings", equalTo(2))
        .body("recipeItems", hasSize(1))
        .body("recipeItems[0].itemName", equalTo("Flour"))
        .body("recipeItems[0].quantity", equalTo(500.0F))
        .body("recipeItems[0].unit", equalTo("GRAM"));
  }

  @Test
  void testGetRecipeDetails__volumeItemAboveOneLiter__displaysAsLiter() {
    User user = userFixture.create();
    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);
    Recipe recipe = recipeFixture.create(user);
    recipeFixture.addItem(recipe, milk, new BigDecimal("1500"));
    asUser(user)
        .get("/recipes/{id}", recipe.getId())
        .then()
        .assertSuccess()
        .body("recipeItems[0].quantity", equalTo(1.5F))
        .body("recipeItems[0].unit", equalTo("LITER"));
  }

  @Test
  void testGetRecipeDetails__recipeDoesNotExist__returnsNotFound() {
    User user = userFixture.create();
    asUser(user)
        .get("/recipes/{id}", 999999L)
        .then()
        .assertNotFound()
        .body("errors[0].code", equalTo("RECIPE_NOT_FOUND"));
  }

  @Test
  void testGetRecipeDetails__belongsToOtherUser__returnsNotFound() {
    User user = userFixture.create();
    User otherUser = userFixture.create();
    Recipe recipe = recipeFixture.create(otherUser);
    asUser(user)
        .get("/recipes/{id}", recipe.getId())
        .then()
        .assertNotFound()
        .body("errors[0].code", equalTo("RECIPE_NOT_FOUND"));
  }

  @Test
  void testGetRecipeDetails__unauthenticated__returnsUnauthorized() {
    asGuest().get("/recipes/{id}", 1L).then().assertUnauthorized();
  }

  @Test
  void testCreateRecipe__validRequest__createsRecipeWithItems() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Item eggs = itemFixture.create("Eggs", MeasurementType.COUNT);
    asUser(user)
        .body(
            createBody(
                "Bread",
                2,
                List.of(
                    itemBody(flour.getId(), "500", MeasurementUnit.GRAM),
                    itemBody(eggs.getId(), "2", MeasurementUnit.PIECE))))
        .post("/recipes")
        .then()
        .assertSuccess()
        .body("name", equalTo("Bread"))
        .body("servings", equalTo(2))
        .body("recipeItems", hasSize(2))
        .body("recipeItems.itemName", containsInAnyOrder("Flour", "Eggs"));
    assertThat(recipeRepository.count()).isEqualTo(1);
    assertThat(recipeItemRepository.count()).isEqualTo(2);
  }

  @Test
  void testCreateRecipe__withDescription__persistsDescription() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    asUser(user)
        .body(
            createBody(
                "Bread",
                "Crunchy loaf",
                2,
                List.of(itemBody(flour.getId(), "500", MeasurementUnit.GRAM))))
        .post("/recipes")
        .then()
        .assertSuccess()
        .body("description", equalTo("Crunchy loaf"));
  }

  @Test
  void testCreateRecipe__quantitiesConvertedToCanonical__persistsBaseUnits() {
    User user = userFixture.create();
    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Item eggs = itemFixture.create("Eggs", MeasurementType.COUNT);
    asUser(user)
        .body(
            createBody(
                "Cake",
                4,
                List.of(
                    itemBody(milk.getId(), "1.5", MeasurementUnit.LITER),
                    itemBody(flour.getId(), "500", MeasurementUnit.GRAM),
                    itemBody(eggs.getId(), "3", MeasurementUnit.PIECE))))
        .post("/recipes")
        .then()
        .assertSuccess();
    Map<Long, BigDecimal> stored =
        recipeItemRepository.findAll().stream()
            .collect(
                java.util.stream.Collectors.toMap(
                    ri -> ri.getItem().getId(), RecipeItem::getQuantity));
    assertThat(stored.get(milk.getId())).isEqualByComparingTo("1500");
    assertThat(stored.get(flour.getId())).isEqualByComparingTo("500");
    assertThat(stored.get(eggs.getId())).isEqualByComparingTo("3");
  }

  @Test
  void testCreateRecipe__blankName__returnsBadRequest() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    asUser(user)
        .body(createBody("   ", 2, List.of(itemBody(flour.getId(), "500", MeasurementUnit.GRAM))))
        .post("/recipes")
        .then()
        .assertBadRequest()
        .body("errors[0].code", equalTo("BAD_REQUEST"));
  }

  @Test
  void testCreateRecipe__nonPositiveServings__returnsBadRequest() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    asUser(user)
        .body(createBody("Bread", 0, List.of(itemBody(flour.getId(), "500", MeasurementUnit.GRAM))))
        .post("/recipes")
        .then()
        .assertBadRequest();
  }

  @Test
  void testCreateRecipe__emptyItems__returnsBadRequest() {
    User user = userFixture.create();
    asUser(user).body(createBody("Bread", 2, List.of())).post("/recipes").then().assertBadRequest();
    assertThat(recipeRepository.count()).isZero();
  }

  @Test
  void testCreateRecipe__duplicateItemIds__returnsBadRequest() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    asUser(user)
        .body(
            createBody(
                "Bread",
                2,
                List.of(
                    itemBody(flour.getId(), "500", MeasurementUnit.GRAM),
                    itemBody(flour.getId(), "200", MeasurementUnit.GRAM))))
        .post("/recipes")
        .then()
        .assertBadRequest()
        .body("errors[0].code", equalTo("DUPLICATE_ITEM"));
    assertThat(recipeRepository.count()).isZero();
  }

  @Test
  void testCreateRecipe__unknownItemId__returnsNotFound() {
    User user = userFixture.create();
    asUser(user)
        .body(createBody("Bread", 2, List.of(itemBody(999999L, "500", MeasurementUnit.GRAM))))
        .post("/recipes")
        .then()
        .assertNotFound()
        .body("errors[0].code", equalTo("ITEM_NOT_FOUND"));
    assertThat(recipeRepository.count()).isZero();
  }

  @Test
  void testCreateRecipe__incompatibleUnit__returnsBadRequest() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    asUser(user)
        .body(
            createBody("Bread", 2, List.of(itemBody(flour.getId(), "500", MeasurementUnit.LITER))))
        .post("/recipes")
        .then()
        .assertBadRequest()
        .body("errors[0].code", equalTo("INVALID_MEASUREMENT"));
  }

  @Test
  void testCreateRecipe__countItemWithFractionalQuantity__returnsBadRequest() {
    User user = userFixture.create();
    Item egg = itemFixture.create("Egg", MeasurementType.COUNT);
    asUser(user)
        .body(
            createBody("Omelette", 1, List.of(itemBody(egg.getId(), "1.5", MeasurementUnit.PIECE))))
        .post("/recipes")
        .then()
        .assertBadRequest()
        .body("errors[0].code", equalTo("INVALID_COUNT_QUANTITY"));
  }

  @Test
  void testCreateRecipe__unauthenticated__returnsUnauthorized() {
    asGuest().body(createBody("Bread", 2, List.of())).post("/recipes").then().assertUnauthorized();
  }

  @Test
  void testUpdateRecipe__nameOnly__updatesNameAndLeavesItemsIntact() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Recipe recipe = recipeFixture.create(user, "Bread", 2);
    recipeFixture.addItem(recipe, flour, new BigDecimal("500"));
    asUser(user)
        .body(patchBody("Sourdough", null, null))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertSuccess()
        .body("name", equalTo("Sourdough"))
        .body("recipeItems", hasSize(1))
        .body("recipeItems[0].itemName", equalTo("Flour"));
  }

  @Test
  void testUpdateRecipe__servingsOnly__updatesServings() {
    User user = userFixture.create();
    Recipe recipe = recipeFixture.create(user, "Bread", 2);
    asUser(user)
        .body(patchBody(null, 6, null))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertSuccess()
        .body("servings", equalTo(6));
    assertThat(recipeRepository.findById(recipe.getId()).orElseThrow().getServings()).isEqualTo(6);
  }

  @Test
  void testUpdateRecipe__itemsOnly__replacesItems() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Item eggs = itemFixture.create("Eggs", MeasurementType.COUNT);
    Recipe recipe = recipeFixture.create(user, "Bread", 2);
    recipeFixture.addItem(recipe, flour, new BigDecimal("500"));
    asUser(user)
        .body(patchBody(null, null, List.of(itemBody(eggs.getId(), "3", MeasurementUnit.PIECE))))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertSuccess()
        .body("recipeItems", hasSize(1))
        .body("recipeItems[0].itemName", equalTo("Eggs"));
    assertThat(recipeItemRepository.count()).isEqualTo(1);
  }

  @Test
  void testUpdateRecipe__itemsSubset__removesMissingItems() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Item eggs = itemFixture.create("Eggs", MeasurementType.COUNT);
    Recipe recipe = recipeFixture.create(user, "Bread", 2);
    recipeFixture.addItem(recipe, flour, new BigDecimal("500"));
    recipeFixture.addItem(recipe, eggs, new BigDecimal("2"));
    asUser(user)
        .body(patchBody(null, null, List.of(itemBody(flour.getId(), "500", MeasurementUnit.GRAM))))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertSuccess()
        .body("recipeItems", hasSize(1))
        .body("recipeItems[0].itemName", equalTo("Flour"));
    assertThat(recipeItemRepository.count()).isEqualTo(1);
  }

  @Test
  void testUpdateRecipe__emptyItems__clearsAllItems() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Recipe recipe = recipeFixture.create(user);
    recipeFixture.addItem(recipe, flour, new BigDecimal("500"));
    asUser(user)
        .body(patchBody(null, null, List.of()))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertSuccess()
        .body("recipeItems", hasSize(0));
    assertThat(recipeItemRepository.count()).isZero();
  }

  @Test
  void testUpdateRecipe__blankName__returnsBadRequest() {
    User user = userFixture.create();
    Recipe recipe = recipeFixture.create(user);
    asUser(user)
        .body(patchBody("   ", null, null))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertBadRequest();
  }

  @Test
  void testUpdateRecipe__recipeDoesNotExist__returnsNotFound() {
    User user = userFixture.create();
    asUser(user)
        .body(patchBody("New Name", null, null))
        .patch("/recipes/{id}", 999999L)
        .then()
        .assertNotFound();
  }

  @Test
  void testUpdateRecipe__belongsToOtherUser__returnsNotFound() {
    User user = userFixture.create();
    User otherUser = userFixture.create();
    Recipe recipe = recipeFixture.create(otherUser, "Other's Bread", 2);
    asUser(user)
        .body(patchBody("Stolen", null, null))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertNotFound();
    assertThat(recipeRepository.findById(recipe.getId()).orElseThrow().getName())
        .isEqualTo("Other's Bread");
  }

  @Test
  void testUpdateRecipe__duplicateItemIds__returnsBadRequest() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Recipe recipe = recipeFixture.create(user);
    asUser(user)
        .body(
            patchBody(
                null,
                null,
                List.of(
                    itemBody(flour.getId(), "500", MeasurementUnit.GRAM),
                    itemBody(flour.getId(), "200", MeasurementUnit.GRAM))))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertBadRequest()
        .body("errors[0].code", equalTo("DUPLICATE_ITEM"));
  }

  @Test
  void testUpdateRecipe__incompatibleUnitOnExistingItem__returnsBadRequest() {
    User user = userFixture.create();
    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);
    Recipe recipe = recipeFixture.create(user);
    recipeFixture.addItem(recipe, milk, new BigDecimal("500"));
    asUser(user)
        .body(patchBody(null, null, List.of(itemBody(milk.getId(), "500", MeasurementUnit.GRAM))))
        .patch("/recipes/{id}", recipe.getId())
        .then()
        .assertBadRequest()
        .body("errors[0].code", equalTo("INVALID_MEASUREMENT"));
  }

  @Test
  void testUpdateRecipe__unauthenticated__returnsUnauthorized() {
    asGuest()
        .body(patchBody("New", null, null))
        .patch("/recipes/{id}", 1L)
        .then()
        .assertUnauthorized();
  }

  @Test
  void testDeleteRecipe__existingRecipe__deletesItAndItsItems() {
    User user = userFixture.create();
    Item flour = itemFixture.create("Flour", MeasurementType.MASS);
    Recipe recipe = recipeFixture.create(user);
    recipeFixture.addItem(recipe, flour, new BigDecimal("500"));
    asUser(user).delete("/recipes/{id}", recipe.getId()).then().assertSuccess();
    assertThat(recipeRepository.findById(recipe.getId())).isEmpty();
    assertThat(recipeItemRepository.count()).isZero();
  }

  @Test
  void testDeleteRecipe__doesNotExist__returnsSuccess() {
    User user = userFixture.create();
    asUser(user).delete("/recipes/{id}", 999999L).then().assertSuccess();
  }

  @Test
  void testDeleteRecipe__belongsToOtherUser__doesNotDeleteIt() {
    User user = userFixture.create();
    User otherUser = userFixture.create();
    Recipe recipe = recipeFixture.create(otherUser);
    asUser(user).delete("/recipes/{id}", recipe.getId()).then().assertSuccess();
    assertThat(recipeRepository.findById(recipe.getId())).isPresent();
  }

  @Test
  void testDeleteRecipe__unauthenticated__returnsUnauthorized() {
    asGuest().delete("/recipes/{id}", 1L).then().assertUnauthorized();
  }

  private Map<String, Object> createBody(
      String name, int servings, List<Map<String, Object>> items) {
    return Map.of("name", name, "servings", servings, "items", items);
  }

  private Map<String, Object> createBody(
      String name, String description, int servings, List<Map<String, Object>> items) {
    return Map.of("name", name, "description", description, "servings", servings, "items", items);
  }

  private Map<String, Object> patchBody(
      String name, Integer servings, List<Map<String, Object>> items) {
    Map<String, Object> map = new HashMap<>();
    if (name != null) map.put("name", name);
    if (servings != null) map.put("servings", servings);
    if (items != null) map.put("items", items);
    return map;
  }

  private Map<String, Object> itemBody(Long itemId, String quantity, MeasurementUnit unit) {
    return Map.of("itemId", itemId, "quantity", new BigDecimal(quantity), "unit", unit.name());
  }
}
