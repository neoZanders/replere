package io.github.neoZanders.replere.feature.recipe.domain;

import io.github.neoZanders.replere.feature.user.domain.User;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "recipes")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Recipe {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "user_id", nullable = false)
  private User owner;

  @Column(nullable = false)
  private String name;

  @Column private String description;

  @Column private int servings;

  @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<RecipeItem> items = new ArrayList<>();

  public static Recipe of(User owner, String name, String description, int servings) {
    Recipe recipe = new Recipe();
    recipe.owner = owner;
    recipe.name = name;
    recipe.description = description;
    recipe.servings = servings;
    return recipe;
  }
}
