package com.mcon152.recipeshare.service;

import com.mcon152.recipeshare.Recipe;
import com.mcon152.recipeshare.repository.RecipeRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Assignment: Implement all TODOs using Mockito features covered in class:
 *  - @Mock, @InjectMocks, @Captor, @ExtendWith(MockitoExtension.class)
 *  - Stubbing: thenReturn / thenAnswer / thenThrow
 *  - Verifications: verify(...), times/never/atLeast..., verifyNoMoreInteractions
 *  - InOrder (where meaningful)
 *  - Void stubbing: doNothing / doThrow (use deleteById for this)
 *  - Matchers: any(), eq(), argThat()
 *  - ArgumentCaptor
 *  - (Optional) Spy demo if you introduce a small helper in tests
 *
 * NOTE: This is a pure unit test. Do NOT start a Spring context.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RecipeService (Mockito) — Assignment Skeleton")
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeServiceImpl recipeService; // CUT implements RecipeService

    @Captor
    private ArgumentCaptor<Recipe> recipeCaptor;

    // --- Helpers for sample data ---

    private Recipe newRecipeNoId() {
        return new Recipe(
                null,
                "Chocolate Cake",
                "Moist chocolate cake",
                "flour, eggs, cocoa",
                "mix, bake",
                8
        );
    }

    private Recipe savedRecipe(long id) {
        return new Recipe(
                id,
                "Chocolate Cake",
                "Moist chocolate cake",
                "flour, eggs, cocoa",
                "mix, bake",
                8
        );
    }

    // ------------------ addRecipe ------------------

    @Nested
    @DisplayName("addRecipe(Recipe)")
    class AddRecipe {

        @Test
        @DisplayName("returns saved entity (thenReturn) and calls repository.save once")
        void returnsSaved_andSavesOnce() {
            // TODO:
            // 1) when(recipeRepository.save(...)).thenReturn(savedRecipe(1L))
            // 2) call recipeService.addRecipe(newRecipeNoId())
            // 3) assert non-null id and fields
            // 4) verify(recipeRepository).save(any(Recipe.class)); verifyNoMoreInteractions(recipeRepository)

            //See code below as an example answer

            Recipe input = newRecipeNoId();
            Recipe saved = savedRecipe(1L);

            when(recipeRepository.save(any(Recipe.class))).thenReturn(saved);

            Recipe out = recipeService.addRecipe(input);
            assertEquals(1L, out.getId());
            assertEquals(saved, out);

            verify(recipeRepository).save(any(Recipe.class));
            verifyNoMoreInteractions(recipeRepository);
        }

        @Test
        @DisplayName("assigns ID dynamically (thenAnswer) and captures argument")
        void assignsId_thenAnswer_andCaptures() {
            // TODO:
            // 1) Use thenAnswer to return a new Recipe with id=1L, copying fields from arg
            // 2) capture the arg with ArgumentCaptor and assert title, id==null pre-save

            //See code below as an example answer

            when(recipeRepository.save(any(Recipe.class))).thenAnswer(inv -> {
                Recipe r = inv.getArgument(0);
                return new Recipe(1L, r.getTitle(), r.getDescription(),
                        r.getIngredients(), r.getInstructions(), r.getServings());
            });

            Recipe out = recipeService.addRecipe(newRecipeNoId());
            assertEquals(1L, out.getId());

            verify(recipeRepository).save(recipeCaptor.capture());
            Recipe sent = recipeCaptor.getValue();
            assertNull(sent.getId()); // before persistence
            assertEquals("Chocolate Cake", sent.getTitle());
        }

        @Test
        @DisplayName("propagates repository failure (thenThrow)")
        void propagatesRepositoryFailure() {
            // TODO:
            // when(recipeRepository.save(any())).thenThrow(new IllegalStateException("DB down"))
            // assertThrows on recipeService.addRecipe(...)
            when(recipeRepository.save(any())).thenThrow(new IllegalStateException("DB down"));
                    assertThrows(IllegalStateException.class, () -> recipeService.addRecipe(newRecipeNoId()));
        }
    }

    // ------------------ getAllRecipes ------------------

    @Nested
    @DisplayName("getAllRecipes()")
    class GetAllRecipes {

        @Test
        @DisplayName("returns list from repository")
        void returnsList() {
            // TODO:
            //done!
            // when(recipeRepository.findAll()).thenReturn(List.of(...))
            // assert same size/content; verify(findAll)
            Recipe recipe1 = new Recipe();
            Recipe recipe2= new Recipe();

            when(recipeRepository.findAll()).thenReturn(List.of(recipe1,recipe2));
            assertEquals(List.of(recipe1,recipe2), recipeService.getAllRecipes());
            verify(recipeRepository).findAll();
        }
    }

    // ------------------ getRecipeById ------------------

    @Nested
    @DisplayName("getRecipeById(long)")
    class GetById {

        @Test
        @DisplayName("returns Optional.present when found")
        void present() {
            // TODO: stub findById(1L)->Optional.of(savedRecipe(1L)), assert present
            Recipe recipe = new Recipe(1L, "Cake", "Delicious cake", "Flour, Sugar, Eggs", "Mix and bake", 8);
            when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));
            var result = recipeService.getRecipeById(1L);
            assertTrue(result.isPresent());
            assertEquals(recipe, result.get());
            verify(recipeRepository).findById(1L);

        }

        @Test
        @DisplayName("returns Optional.empty when missing")
        void empty() {
            // TODO: stub Optional.empty, assert empty
            when(recipeRepository.findById(1L)).thenReturn(Optional.empty());
            assertTrue(recipeService.getRecipeById(1L).isEmpty());
            verify(recipeRepository).findById(1L);
        }
    }

    // ------------------ deleteRecipe ------------------

    @Nested
    @DisplayName("deleteRecipe(long)")
    class DeleteRecipe {

        @Test
        @DisplayName("returns true when entity existed")
        void returnsTrue_whenExists() {
            // TODO:
            // when(recipeRepository.existsById(id)).thenReturn(true)
            // doNothing().when(recipeRepository).deleteById(id)
            // assert true; verify order: existsById -> deleteById
            Recipe recipe = new Recipe(1L, "Cake", "Delicious cake", "Flour, Sugar, Eggs", "Mix and bake", 8);
            when(recipeRepository.existsById(1L)).thenReturn(true);
            doNothing().when(recipeRepository).deleteById(1L);
            boolean result = recipeService.deleteRecipe(1L);
            assertTrue(result);
            InOrder inOrder = inOrder(recipeRepository);
            inOrder.verify(recipeRepository).existsById(1L);
            inOrder.verify(recipeRepository).deleteById(1L);
        }

        @Test
        @DisplayName("returns false when missing (never deletes)")
        void returnsFalse_whenMissing() {
            // TODO: existsById -> false; assert false; verify deleteById never called
            when(recipeRepository.existsById(1L)).thenReturn(false);
            assertFalse(recipeService.deleteRecipe(1L));
            verify(recipeRepository, never()).deleteById(1L);
        }

        @Test
        @DisplayName("propagates delete error (doThrow)")
        void propagatesDeleteError() {
            // TODO: existsById -> true; doThrow(...) on deleteById; assertThrows
            Recipe recipe = new Recipe(1L, "Cake", "Delicious cake", "Flour, Sugar, Eggs", "Mix and bake", 8);
            when(recipeRepository.existsById(1L)).thenReturn(true);
            doThrow(new IllegalStateException("Deleted")).when(recipeRepository).deleteById(1L);
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
                recipeService.deleteRecipe(1L);
            });
            assertEquals("Deleted", ex.getMessage());
        }
    }

    // ------------------ updateRecipe ------------------

    @Nested
    @DisplayName("updateRecipe(long, Recipe)")
    class UpdateRecipe {

        @Test
        @DisplayName("returns updated entity when exists")
        void returnsUpdated_whenExists() {
            // TODO:
            // findById -> present(existing)
            // save(...) -> updatedSaved
            // assert Optional.present & fields updated
            // capture arg and assert values
            Recipe existing = new Recipe(1L, "Cake", "Delicious cake", "Flour, Sugar, Eggs", "Mix and bake", 8);
            when(recipeRepository.findById(1L)).thenReturn(Optional.of(existing));
            Recipe updatedSaved = new Recipe(1L, "Cake", "New description", "Flour, Sugar", "Mix and bake", 8);
            when(recipeRepository.save(any(Recipe.class))).thenReturn(updatedSaved);
            Recipe updatedData = new Recipe();
            updatedData.setDescription("New description");
            updatedData.setIngredients("Flour, Sugar");
            updatedData.setInstructions("Mix and bake");

            Optional<Recipe> result = recipeService.updateRecipe(1L, updatedData);

            assertTrue(result.isPresent());
            assertEquals("New description", result.get().getDescription());
            assertEquals("Flour, Sugar", result.get().getIngredients());
            assertEquals("Mix and bake", result.get().getInstructions());

            ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
            verify(recipeRepository).save(captor.capture());

            Recipe savedArg = captor.getValue();
            assertEquals("New description", savedArg.getDescription());
            assertEquals("Flour, Sugar", savedArg.getIngredients());
            assertEquals("Mix and bake", savedArg.getInstructions());
         }


        @Test
        @DisplayName("returns empty when entity missing")
        void returnsEmpty_whenMissing() {
            // TODO: findById -> empty; assert Optional.empty; verify save never called
            when(recipeRepository.findById(1L)).thenReturn(Optional.empty());
            Optional<Recipe> result = recipeService.updateRecipe(1L, new Recipe());
            assertTrue(result.isEmpty());
            verify(recipeRepository, never()).save(any(Recipe.class));
        }
    }

    // ------------------ patchRecipe ------------------

    @Nested
    @DisplayName("patchRecipe(long, Recipe)")
    class PatchRecipe {

        @Test
        @DisplayName("applies only non-null fields (argThat)")
        void appliesNonNullFields_only() {
            // TODO:
            // findById -> present(existing)
            // provide partial with only title set
            // repository.save returns the modified entity (use thenAnswer echo)
            // verify save(argThat(...)) to ensure unchanged fields remain as-is
            Recipe existing = new Recipe(1L, "Cake", "Delicious cake", "Flour, Sugar, Eggs", "Mix and bake", 8);
            when(recipeRepository.findById(1L)).thenReturn(Optional.of(existing));

            Recipe partial = new Recipe();
            partial.setTitle("Pie");
            when(recipeRepository.save(any(Recipe.class))).thenAnswer(invocation -> invocation.getArgument(0));
            Optional<Recipe> result = recipeService.patchRecipe(1L, partial);
            assertTrue(result.isPresent());
            assertEquals("Pie", result.get().getTitle());

            assertEquals("Delicious cake", result.get().getDescription());
            assertEquals("Flour, Sugar, Eggs", result.get().getIngredients());
            assertEquals("Mix and bake", result.get().getInstructions());
            assertEquals(8, result.get().getServings());

            verify(recipeRepository).save(argThat(r ->
                    r.getTitle().equals("Pie") &&
                            r.getDescription().equals("Delicious cake") &&
                            r.getIngredients().equals("Flour, Sugar, Eggs") &&
                            r.getInstructions().equals("Mix and bake") &&
                            r.getServings() == 8
            ));
        }

        @Test
        @DisplayName("returns empty when entity missing")
        void returnsEmpty_whenMissing() {
            // TODO: findById -> empty; assert Optional.empty; verify save never called
            when(recipeRepository.findById(1L)).thenReturn(Optional.empty());
            Optional<Recipe> result = recipeService.updateRecipe(1L, new Recipe());
            assertTrue(result.isEmpty());
            verify(recipeRepository, never()).save(any(Recipe.class));
         }
    }

    // ------------------ extra practice ------------------

    @Nested
    @DisplayName("Advanced stubbing & verification")
    class Advanced {

        @Test
        @DisplayName("consecutive stubs on existsById (true, false)")
        void consecutiveStubs_existsById() {
            // TODO: when(existsById(1L)).thenReturn(true, false); verify two calls and no more

            when(recipeRepository.existsById(1L)).thenReturn(true, false);
            boolean firstCall = recipeService.deleteRecipe(1L);
            boolean secondCall = recipeService.deleteRecipe(1L);
            assertTrue(firstCall);
            assertFalse(secondCall);


            verify(recipeRepository, times(2)).existsById(1L);
            verify(recipeRepository, times(1)).deleteById(1L);
            verifyNoMoreInteractions(recipeRepository);
        }
         }
    }

