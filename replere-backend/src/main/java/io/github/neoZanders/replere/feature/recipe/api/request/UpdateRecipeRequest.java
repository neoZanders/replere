package io.github.neoZanders.replere.feature.recipe.api.request;

import io.github.neoZanders.replere.common.web.validation.NullOrNotBlank;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record UpdateRecipeRequest(
    @NullOrNotBlank String name,
    String description,
    @Positive Integer servings,
    @Valid List<RequestItem> items) {}
