package edu.ncsu.csc326.wolfcafe.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.mapper.IngredientMapper;
import edu.ncsu.csc326.wolfcafe.mapper.RecipeMapper;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
import edu.ncsu.csc326.wolfcafe.service.RecipeService;

@SpringBootTest
@AutoConfigureMockMvc
public class MakeRecipeControllerTest {

  @Autowired
  private RecipeService recipeService;

  @Autowired
  private InventoryRepository inventoryRepository;

  @Autowired
  private IngredientRepository ingredientRepository;

  @Autowired
  private RecipeRepository recipeRepository;

  @Autowired
  private MockMvc mockMvc;

  @BeforeEach
  public void setUp() {
    inventoryRepository.deleteAll();
    recipeRepository.deleteAll();
    ingredientRepository.deleteAll();
  }


  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  public void testMakeRecipe() throws Exception {
    IngredientDto ingredientDto = new IngredientDto("Coffee", 100);
    ingredientRepository.save(IngredientMapper.mapToIngredient(ingredientDto));

    RecipeDto recipeDto = new RecipeDto(1L, "MakeRecipeTest", 100);
    recipeRepository.save(RecipeMapper.mapToRecipe(recipeDto));

    mockMvc.perform(post("/api/makerecipe/" + recipeDto.getName())
        .contentType(MediaType.APPLICATION_JSON)
        .content("100"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").value(0));
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  public void testMakeRecipeNotFound() throws Exception {
    mockMvc.perform(post("/api/makerecipe/MakeRecipeTest")
        .contentType(MediaType.APPLICATION_JSON)
        .content("100"))
        .andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  public void testMakeRecipeNotEnoughPaid() throws Exception {
    IngredientDto ingredientDto = new IngredientDto("Coffee", 100);
    ingredientRepository.save(IngredientMapper.mapToIngredient(ingredientDto));

    RecipeDto recipeDto = new RecipeDto(1L, "MakeRecipeTest", 100);
    recipeRepository.save(RecipeMapper.mapToRecipe(recipeDto));

    mockMvc.perform(post("/api/makerecipe/" + recipeDto.getName())
        .contentType(MediaType.APPLICATION_JSON)
        .content("50"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$").value("MakeRecipeTest costs 100. You paid 50"));
  }

  @Test
  @WithMockUser(username = "admin", roles = "ADMIN")
  public void testMakeRecipeNotEnoughIngredients() throws Exception {
    IngredientDto ingredientDto = new IngredientDto("Coffee", 0);
    ingredientRepository.save(IngredientMapper.mapToIngredient(ingredientDto));

    RecipeDto recipeDto = new RecipeDto(1L, "MakeRecipeTest", 100);
    recipeDto.addIngredient(ingredientDto.getIngredientType(), 1);
    recipeService.createRecipe(recipeDto);

    mockMvc.perform(post("/api/makerecipe/" + recipeDto.getName())
        .contentType(MediaType.APPLICATION_JSON)
        .content("100"))
        .andExpect(status().isBadRequest());
  }

}
