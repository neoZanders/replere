package io.github.neoZanders.stockit.integrationtest.pantry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

import io.github.neoZanders.stockit.feature.item.domain.Item;
import io.github.neoZanders.stockit.feature.item.domain.MeasurementType;
import io.github.neoZanders.stockit.feature.item.domain.MeasurementUnit;
import io.github.neoZanders.stockit.feature.pantry.persistence.PantryItemRepository;
import io.github.neoZanders.stockit.feature.user.domain.User;
import io.github.neoZanders.stockit.integrationtest.IntegrationTestBase;
import io.github.neoZanders.stockit.integrationtest.fixture.ItemFixture;
import io.github.neoZanders.stockit.integrationtest.fixture.PantryItemFixture;
import io.github.neoZanders.stockit.integrationtest.fixture.UserFixture;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class PantryControllerIntegrationTest extends IntegrationTestBase {

  @Autowired private UserFixture userFixture;

  @Autowired private ItemFixture itemFixture;

  @Autowired private PantryItemFixture pantryItemFixture;

  @Autowired private PantryItemRepository pantryItemRepository;

  @Test
  void testListPantry__emptyPantry__returnsEmptyPage() {
    User user = userFixture.create();

    asUser(user)
        .get("/pantry")
        .then()
        .assertSuccess()
        .body("content", hasSize(0))
        .body("totalElements", equalTo(0));
  }

  @Test
  void testListPantry__userHasItems__returnsUsersPantryItems() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);
    Item eggs = itemFixture.create("Eggs", MeasurementType.COUNT);

    pantryItemFixture.create(user, milk, new BigDecimal("1500"));
    pantryItemFixture.create(user, eggs, new BigDecimal("6"));

    asUser(user)
        .get("/pantry")
        .then()
        .assertSuccess()
        .body("content", hasSize(2))
        .body("totalElements", equalTo(2));
  }

  @Test
  void testListPantry__otherUserHasItems__doesNotReturnOtherUsersItems() {
    User user = userFixture.create();
    User otherUser = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    pantryItemFixture.create(otherUser, milk, new BigDecimal("1000"));

    asUser(user)
        .get("/pantry")
        .then()
        .assertSuccess()
        .body("content", hasSize(0))
        .body("totalElements", equalTo(0));
  }

  @Test
  void testListPantry__pageSizeOne__returnsOneItem() {
    User user = userFixture.create();

    Item first = itemFixture.create("Apples");
    Item second = itemFixture.create("Bananas");

    pantryItemFixture.create(user, first);
    pantryItemFixture.create(user, second);

    asUser(user)
        .queryParam("page", 0)
        .queryParam("size", 1)
        .get("/pantry")
        .then()
        .assertSuccess()
        .body("content", hasSize(1))
        .body("size", equalTo(1))
        .body("totalElements", equalTo(2))
        .body("totalPages", equalTo(2));
  }

  @Test
  void testCreatePantryItem__newItem__createsItemAndPantryItem() {
    User user = userFixture.create();

    asUser(user)
        .body(createPantryItemBody("Milk", "7.5", MeasurementUnit.DECILITER))
        .post("/pantry/items")
        .then()
        .assertSuccess()
        .body("itemId", notNullValue())
        .body("itemName", equalTo("Milk"))
        .body("quantity", equalTo(7.5F))
        .body("unit", equalTo("DECILITER"));

    var pantryItems = pantryItemRepository.findAll();

    assertThat(pantryItems).hasSize(1);
    assertThat(pantryItems.getFirst().getQuantity()).isEqualByComparingTo("750");
  }

  @Test
  void testCreatePantryItem__itemAlreadyExists__reusesExistingItem() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    asUser(user)
        .body(createPantryItemBody("Milk", "5", MeasurementUnit.DECILITER))
        .post("/pantry/items")
        .then()
        .assertSuccess()
        .body("itemId", equalTo(milk.getId().intValue()))
        .body("itemName", equalTo("Milk"));

    var pantryItems = pantryItemRepository.findAll();

    assertThat(pantryItems).hasSize(1);
    assertThat(pantryItems.getFirst().getItem().getId()).isEqualTo(milk.getId());
  }

  @Test
  void testSetPantryItem__existingItemNotInPantry__createsPantryItem() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    asUser(user)
        .body(pantryItemBody("1.5", MeasurementUnit.LITER))
        .put("/pantry/items/{item-id}", milk.getId())
        .then()
        .assertSuccess()
        .body("itemId", equalTo(milk.getId().intValue()))
        .body("quantity", equalTo(1.5F))
        .body("unit", equalTo("LITER"));

    var pantryItem =
        pantryItemRepository.findByUserIdAndItemId(user.getId(), milk.getId()).orElseThrow();

    assertThat(pantryItem.getQuantity()).isEqualByComparingTo("1500");
  }

  @Test
  void testSetPantryItem__itemAlreadyInPantry__replacesQuantity() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    pantryItemFixture.create(user, milk, new BigDecimal("500"));

    asUser(user)
        .body(pantryItemBody("2", MeasurementUnit.LITER))
        .put("/pantry/items/{item-id}", milk.getId())
        .then()
        .assertSuccess()
        .body("quantity", equalTo(2))
        .body("unit", equalTo("LITER"));

    var pantryItem =
        pantryItemRepository.findByUserIdAndItemId(user.getId(), milk.getId()).orElseThrow();

    assertThat(pantryItem.getQuantity()).isEqualByComparingTo("2000");
  }

  @Test
  void testSetPantryItem__unknownItem__returnsNotFound() {
    User user = userFixture.create();

    asUser(user)
        .body(pantryItemBody("1", MeasurementUnit.PIECE))
        .put("/pantry/items/{item-id}", 999999L)
        .then()
        .assertNotFound();
  }

  @Test
  void testUpdatePantryItem__positiveQuantity__addsToExistingQuantity() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    pantryItemFixture.create(user, milk, new BigDecimal("500"));

    asUser(user)
        .body(pantryItemBody("2", MeasurementUnit.DECILITER))
        .patch("/pantry/items/{item-id}", milk.getId())
        .then()
        .assertSuccess();

    var pantryItem =
        pantryItemRepository.findByUserIdAndItemId(user.getId(), milk.getId()).orElseThrow();

    assertThat(pantryItem.getQuantity()).isEqualByComparingTo("700");
  }

  @Test
  void testUpdatePantryItem__negativeQuantity__subtractsFromExistingQuantity() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    pantryItemFixture.create(user, milk, new BigDecimal("500"));

    asUser(user)
        .body(pantryItemBody("-2", MeasurementUnit.DECILITER))
        .patch("/pantry/items/{item-id}", milk.getId())
        .then()
        .assertSuccess();

    var pantryItem =
        pantryItemRepository.findByUserIdAndItemId(user.getId(), milk.getId()).orElseThrow();

    assertThat(pantryItem.getQuantity()).isEqualByComparingTo("300");
  }

  @Test
  void testUpdatePantryItem__pantryItemDoesNotExist__returnsNotFound() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    asUser(user)
        .body(pantryItemBody("1", MeasurementUnit.DECILITER))
        .patch("/pantry/items/{item-id}", milk.getId())
        .then()
        .assertNotFound();
  }

  @Test
  void testUpdatePantryItem__belongsToOtherUser__returnsNotFound() {
    User user = userFixture.create();
    User otherUser = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    pantryItemFixture.create(otherUser, milk, new BigDecimal("1000"));

    asUser(user)
        .body(pantryItemBody("1", MeasurementUnit.DECILITER))
        .patch("/pantry/items/{item-id}", milk.getId())
        .then()
        .assertNotFound();
  }

  @Test
  void testDeletePantryItem__existingPantryItem__deletesIt() {
    User user = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    pantryItemFixture.create(user, milk, new BigDecimal("1000"));

    asUser(user).delete("/pantry/items/{item-id}", milk.getId()).then().assertSuccess();

    assertThat(pantryItemRepository.findByUserIdAndItemId(user.getId(), milk.getId())).isEmpty();
  }

  @Test
  void testDeletePantryItem__pantryItemDoesNotExist__returnsSuccess() {
    User user = userFixture.create();

    asUser(user).delete("/pantry/items/{item-id}", 999999L).then().assertSuccess();
  }

  @Test
  void testDeletePantryItem__belongsToOtherUser__doesNotDeleteIt() {
    User user = userFixture.create();
    User otherUser = userFixture.create();

    Item milk = itemFixture.create("Milk", MeasurementType.VOLUME);

    pantryItemFixture.create(otherUser, milk, new BigDecimal("1000"));

    asUser(user).delete("/pantry/items/{item-id}", milk.getId()).then().assertSuccess();

    assertThat(pantryItemRepository.findByUserIdAndItemId(otherUser.getId(), milk.getId()))
        .isPresent();
  }

  @Test
  void testListPantry__unauthenticated__returnsUnauthorized() {
    asGuest().get("/pantry").then().assertUnauthorized();
  }

  private Map<String, Object> createPantryItemBody(
      String itemName, String quantity, MeasurementUnit unit) {

    return Map.of("itemName", itemName, "quantity", new BigDecimal(quantity), "unit", unit.name());
  }

  private Map<String, Object> pantryItemBody(String quantity, MeasurementUnit unit) {

    return Map.of("quantity", new BigDecimal(quantity), "unit", unit.name());
  }
}
