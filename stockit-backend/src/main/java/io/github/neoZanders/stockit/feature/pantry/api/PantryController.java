package io.github.neoZanders.stockit.feature.pantry.api;

import io.github.neoZanders.stockit.common.web.ErrorMapper;
import io.github.neoZanders.stockit.common.web.HttpResponse;
import io.github.neoZanders.stockit.common.web.PageResponse;
import io.github.neoZanders.stockit.feature.auth.security.currentuser.CurrentUser;
import io.github.neoZanders.stockit.feature.pantry.api.request.CreatePantryItemRequest;
import io.github.neoZanders.stockit.feature.pantry.api.request.SetPantryItemRequest;
import io.github.neoZanders.stockit.feature.pantry.api.request.UpdatePantryItemRequest;
import io.github.neoZanders.stockit.feature.pantry.api.response.PantryItemResponse;
import io.github.neoZanders.stockit.feature.pantry.domain.PantryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pantry")
@RequiredArgsConstructor
public class PantryController {

  private final PantryService pantryService;

  @GetMapping
  HttpResponse<PageResponse<PantryItemResponse>> listPantry(
      CurrentUser currentUser, Pageable pageable, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(pantryService.listPantry(currentUser, pageable), errorMapper);
  }

  @PostMapping("/items")
  HttpResponse<PantryItemResponse> createPantryItem(
      @RequestBody CreatePantryItemRequest createPantryItemRequest,
      CurrentUser currentUser,
      ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        pantryService.createPantryItem(createPantryItemRequest, currentUser), errorMapper);
  }

  @PutMapping("/items/{item-id}")
  HttpResponse<PantryItemResponse> setPantryItem(
      @PathVariable("item-id") Long itemId,
      @RequestBody SetPantryItemRequest setPantryItemRequest,
      CurrentUser currentUser,
      ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        pantryService.setPantryItem(itemId, setPantryItemRequest, currentUser), errorMapper);
  }

  @PatchMapping("/items/{item-id}")
  HttpResponse<PantryItemResponse> updatePantryItem(
      @PathVariable("item-id") Long itemId,
      @RequestBody UpdatePantryItemRequest updatePantryItemRequest,
      CurrentUser currentUser,
      ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        pantryService.updatePantryItemQuantity(itemId, updatePantryItemRequest, currentUser),
        errorMapper);
  }

  @DeleteMapping("/items/{item-id}")
  HttpResponse<Void> deletePantryItem(
      @PathVariable("item-id") Long itemId, CurrentUser currentUser, ErrorMapper errorMapper) {
    return HttpResponse.fromResult(
        pantryService.deletePantryItem(itemId, currentUser), errorMapper);
  }
}
