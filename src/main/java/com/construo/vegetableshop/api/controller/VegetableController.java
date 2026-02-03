package com.construo.vegetableshop.api.controller;

import com.construo.vegetableshop.api.dto.request.CreateVegetableRequest;
import com.construo.vegetableshop.api.dto.request.StockAdjustmentRequest;
import com.construo.vegetableshop.api.dto.request.UpdateStockRequest;
import com.construo.vegetableshop.api.dto.request.UpdateVegetablePriceRequest;
import com.construo.vegetableshop.api.dto.response.VegetableResponse;
import com.construo.vegetableshop.api.mapper.VegetableApiMapper;
import com.construo.vegetableshop.application.service.VegetableService;
import com.construo.vegetableshop.domain.exception.EntityNotFoundException;
import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.valueobject.Money;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vegetables")
public class VegetableController {

    private final VegetableService vegetableService;
    private final VegetableApiMapper vegetableApiMapper;

    public VegetableController(
            final VegetableService vegetableService,
            final VegetableApiMapper vegetableApiMapper) {
        this.vegetableService = vegetableService;
        this.vegetableApiMapper = vegetableApiMapper;
    }

    @PostMapping
    public ResponseEntity<VegetableResponse> createVegetable(@RequestBody final CreateVegetableRequest request) {
        final Money price = request.price() != null ? Money.of(request.price()) : null;
        final int stockQuantity = request.stockQuantity() != null ? request.stockQuantity() : 0;
        final Vegetable vegetable = vegetableService.createVegetable(
                request.name(),
                request.description(),
                price,
                stockQuantity,
                request.categoryId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(vegetableApiMapper.toResponse(vegetable));
    }

    @GetMapping
    public ResponseEntity<List<VegetableResponse>> getAllVegetables(
            @RequestParam(required = false) final Long categoryId,
            @RequestParam(required = false) final Boolean inStock) {
        final List<Vegetable> vegetables;
        if (categoryId != null) {
            vegetables = vegetableService.findByCategoryId(categoryId);
        } else if (Boolean.TRUE.equals(inStock)) {
            vegetables = vegetableService.findInStock();
        } else {
            vegetables = vegetableService.findAll();
        }
        final List<VegetableResponse> responses = vegetables.stream()
                .map(vegetableApiMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VegetableResponse> getVegetableById(@PathVariable final Long id) {
        final Vegetable vegetable = vegetableService.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Vegetable", id));
        return ResponseEntity.ok(vegetableApiMapper.toResponse(vegetable));
    }

    @PutMapping("/{id}/price")
    public ResponseEntity<VegetableResponse> updatePrice(
            @PathVariable final Long id,
            @RequestBody final UpdateVegetablePriceRequest request) {
        final Vegetable vegetable = vegetableService.updatePrice(id, Money.of(request.price()));
        return ResponseEntity.ok(vegetableApiMapper.toResponse(vegetable));
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<VegetableResponse> updateStock(
            @PathVariable final Long id,
            @RequestBody final UpdateStockRequest request) {
        final Vegetable vegetable = vegetableService.updateStockQuantity(id, request.quantity());
        return ResponseEntity.ok(vegetableApiMapper.toResponse(vegetable));
    }

    @PostMapping("/{id}/stock/increase")
    public ResponseEntity<VegetableResponse> increaseStock(
            @PathVariable final Long id,
            @RequestBody final StockAdjustmentRequest request) {
        final Vegetable vegetable = vegetableService.increaseStock(id, request.quantity());
        return ResponseEntity.ok(vegetableApiMapper.toResponse(vegetable));
    }

    @PostMapping("/{id}/stock/decrease")
    public ResponseEntity<VegetableResponse> decreaseStock(
            @PathVariable final Long id,
            @RequestBody final StockAdjustmentRequest request) {
        final Vegetable vegetable = vegetableService.decreaseStock(id, request.quantity());
        return ResponseEntity.ok(vegetableApiMapper.toResponse(vegetable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVegetable(@PathVariable final Long id) {
        vegetableService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
