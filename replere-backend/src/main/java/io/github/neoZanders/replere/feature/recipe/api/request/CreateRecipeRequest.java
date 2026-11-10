package io.github.neoZanders.replere.feature.recipe.api.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record CreateRecipeRequest(
    @NotBlank String name,
    String description,
    @Positive int servings,
    @NotEmpty @Valid List<RequestItem> items) {}
