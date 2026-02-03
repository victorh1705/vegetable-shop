package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.ApiTestBase;
import com.construo.vegetableshop.api.dto.request.CreateCategoryRequest;
import com.construo.vegetableshop.api.dto.request.UpdateCategoryRequest;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.construo.vegetableshop.TestDataFactory.createCategory;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoryControllerIntegrationTest extends ApiTestBase {

    private static final String BASE_URL = "/api/v1/categories";

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldCreateCategory() throws Exception {
        final var request = new CreateCategoryRequest("Root Vegetables", "Vegetables that grow underground");

        performPost(BASE_URL, request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Root Vegetables")))
                .andExpect(jsonPath("$.description", is("Vegetables that grow underground")))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void shouldReturnValidationErrorWhenCreatingCategoryWithMissingName() throws Exception {
        final var request = new CreateCategoryRequest(null, "Some description");

        performPost(BASE_URL, request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Validation Error")));
    }

    @Test
    void shouldReturnValidationErrorWhenCreatingCategoryWithDuplicateName() throws Exception {
        categoryRepository.save(createCategory("Leafy Greens"));

        final var request = new CreateCategoryRequest("Leafy Greens", "Another description");

        performPost(BASE_URL, request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.messages[0]", containsString("already exists")));
    }

    @Test
    void shouldGetAllCategories() throws Exception {
        categoryRepository.save(createCategory("Category One"));
        categoryRepository.save(createCategory("Category Two"));

        performGet(BASE_URL)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldGetCategoryById() throws Exception {
        final var savedCategory = categoryRepository.save(createCategory());

        performGet(BASE_URL + "/" + savedCategory.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedCategory.getId().intValue())))
                .andExpect(jsonPath("$.name", is(savedCategory.getName())));
    }

    @Test
    void shouldReturnNotFoundForNonExistentCategory() throws Exception {
        performGet(BASE_URL + "/999")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void shouldGetCategoryByName() throws Exception {
        final var savedCategory = categoryRepository.save(createCategory("Special Category"));

        performGet(BASE_URL + "/name/Special Category")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Special Category")));
    }

    @Test
    void shouldUpdateCategory() throws Exception {
        final var savedCategory = categoryRepository.save(createCategory());
        final var request = new UpdateCategoryRequest("Updated Name", "Updated Description");

        performPut(BASE_URL + "/" + savedCategory.getId(), request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.description", is("Updated Description")));
    }

    @Test
    void shouldUpdateCategoryNameOnly() throws Exception {
        final var savedCategory = categoryRepository.save(createCategory());
        final var request = new UpdateCategoryRequest("New Name Only", null);

        performPut(BASE_URL + "/" + savedCategory.getId(), request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("New Name Only")));
    }

    @Test
    void shouldDeleteCategory() throws Exception {
        final var savedCategory = categoryRepository.save(createCategory());

        performDelete(BASE_URL + "/" + savedCategory.getId())
                .andExpect(status().isNoContent());

        performGet(BASE_URL + "/" + savedCategory.getId())
                .andExpect(status().isNotFound());
    }
}
