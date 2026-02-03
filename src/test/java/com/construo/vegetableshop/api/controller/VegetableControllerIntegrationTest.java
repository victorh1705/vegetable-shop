package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.ApiTestBase;
import com.construo.vegetableshop.api.dto.request.CreateVegetableRequest;
import com.construo.vegetableshop.api.dto.request.StockAdjustmentRequest;
import com.construo.vegetableshop.api.dto.request.UpdateStockRequest;
import com.construo.vegetableshop.api.dto.request.UpdateVegetablePriceRequest;
import com.construo.vegetableshop.domain.model.Category;
import com.construo.vegetableshop.domain.repository.CategoryRepository;
import com.construo.vegetableshop.domain.repository.VegetableRepository;
import com.construo.vegetableshop.domain.valueobject.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static com.construo.vegetableshop.TestDataFactory.createCategory;
import static com.construo.vegetableshop.TestDataFactory.createVegetable;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VegetableControllerIntegrationTest extends ApiTestBase {

    private static final String BASE_URL = "/api/v1/vegetables";

    @Autowired
    private VegetableRepository vegetableRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category savedCategory;

    @BeforeEach
    void setUp() {
        savedCategory = categoryRepository.save(createCategory());
    }

    @Test
    void shouldCreateVegetable() throws Exception {
        final var request = new CreateVegetableRequest(
                "Carrots",
                "Fresh organic carrots",
                BigDecimal.valueOf(3.99),
                50,
                savedCategory.getId()
        );

        performPost(BASE_URL, request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Carrots")))
                .andExpect(jsonPath("$.description", is("Fresh organic carrots")))
                .andExpect(jsonPath("$.price", is(3.99)))
                .andExpect(jsonPath("$.stockQuantity", is(50)))
                .andExpect(jsonPath("$.categoryId", is(savedCategory.getId().intValue())))
                .andExpect(jsonPath("$.inStock", is(true)));
    }

    @Test
    void shouldReturnValidationErrorWhenCreatingVegetableWithMissingFields() throws Exception {
        final var request = new CreateVegetableRequest(null, null, null, null, null);

        performPost(BASE_URL, request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void shouldGetAllVegetables() throws Exception {
        vegetableRepository.save(createVegetable("Spinach", Money.of(2.99), 100, savedCategory.getId()));
        vegetableRepository.save(createVegetable("Kale", Money.of(3.49), 75, savedCategory.getId()));

        performGet(BASE_URL)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldGetVegetablesByCategoryId() throws Exception {
        final var otherCategory = categoryRepository.save(createCategory("Other Category"));
        vegetableRepository.save(createVegetable("Spinach", Money.of(2.99), 100, savedCategory.getId()));
        vegetableRepository.save(createVegetable("Potato", Money.of(1.99), 200, otherCategory.getId()));

        mockMvc.perform(getWithParams(BASE_URL).param("categoryId", savedCategory.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Spinach")));
    }

    @Test
    void shouldGetInStockVegetables() throws Exception {
        vegetableRepository.save(createVegetable("Spinach", Money.of(2.99), 100, savedCategory.getId()));
        vegetableRepository.save(createVegetable("Kale", Money.of(3.49), 0, savedCategory.getId()));

        mockMvc.perform(getWithParams(BASE_URL).param("inStock", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Spinach")));
    }

    @Test
    void shouldGetVegetableById() throws Exception {
        final var savedVegetable = vegetableRepository.save(createVegetable(savedCategory.getId()));

        performGet(BASE_URL + "/" + savedVegetable.getId())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedVegetable.getId().intValue())))
                .andExpect(jsonPath("$.name", is(savedVegetable.getName())));
    }

    @Test
    void shouldReturnNotFoundForNonExistentVegetable() throws Exception {
        performGet(BASE_URL + "/999")
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateVegetablePrice() throws Exception {
        final var savedVegetable = vegetableRepository.save(createVegetable(savedCategory.getId()));
        final var request = new UpdateVegetablePriceRequest(BigDecimal.valueOf(5.99));

        performPut(BASE_URL + "/" + savedVegetable.getId() + "/price", request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price", is(5.99)));
    }

    @Test
    void shouldUpdateStock() throws Exception {
        final var savedVegetable = vegetableRepository.save(createVegetable(savedCategory.getId()));
        final var request = new UpdateStockRequest(200);

        performPut(BASE_URL + "/" + savedVegetable.getId() + "/stock", request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity", is(200)));
    }

    @Test
    void shouldIncreaseStock() throws Exception {
        final var savedVegetable = vegetableRepository.save(createVegetable("Spinach", Money.of(2.99), 100, savedCategory.getId()));
        final var request = new StockAdjustmentRequest(50);

        performPost(BASE_URL + "/" + savedVegetable.getId() + "/stock/increase", request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity", is(150)));
    }

    @Test
    void shouldDecreaseStock() throws Exception {
        final var savedVegetable = vegetableRepository.save(createVegetable("Spinach", Money.of(2.99), 100, savedCategory.getId()));
        final var request = new StockAdjustmentRequest(30);

        performPost(BASE_URL + "/" + savedVegetable.getId() + "/stock/decrease", request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity", is(70)));
    }

    @Test
    void shouldReturnConflictWhenDecreasingStockBelowZero() throws Exception {
        final var savedVegetable = vegetableRepository.save(createVegetable("Spinach", Money.of(2.99), 10, savedCategory.getId()));
        final var request = new StockAdjustmentRequest(50);

        performPost(BASE_URL + "/" + savedVegetable.getId() + "/stock/decrease", request)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void shouldDeleteVegetable() throws Exception {
        final var savedVegetable = vegetableRepository.save(createVegetable(savedCategory.getId()));

        performDelete(BASE_URL + "/" + savedVegetable.getId())
                .andExpect(status().isNoContent());

        performGet(BASE_URL + "/" + savedVegetable.getId())
                .andExpect(status().isNotFound());
    }
}
