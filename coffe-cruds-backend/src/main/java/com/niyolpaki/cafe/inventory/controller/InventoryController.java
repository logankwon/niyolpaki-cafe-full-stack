package com.niyolpaki.cafe.inventory.controller;

import com.niyolpaki.cafe.inventory.dto.InventoryItemRequest;
import com.niyolpaki.cafe.inventory.dto.InventoryItemView;
import com.niyolpaki.cafe.inventory.service.InventoryService;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/coffeecore/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final ResponseHandler responseHandler;

    public InventoryController(InventoryService inventoryService, ResponseHandler responseHandler) {
        this.inventoryService = inventoryService;
        this.responseHandler = responseHandler;
    }

    @GetMapping
    @PreAuthorize("@access.allow('INVENTARIO')")
    public ResponseEntity<ApiEnvelope<List<InventoryItemView>>> list() {
        return responseHandler.ok(inventoryService.list());
    }

    @PostMapping
    @PreAuthorize("@access.edit('INVENTARIO')")
    public ResponseEntity<ApiEnvelope<InventoryItemView>> create(@Valid @RequestBody InventoryItemRequest request) {
        return responseHandler.ok("Insumo registrado", inventoryService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@access.edit('INVENTARIO')")
    public ResponseEntity<ApiEnvelope<InventoryItemView>> update(
            @PathVariable Long id,
            @Valid @RequestBody InventoryItemRequest request
    ) {
        return responseHandler.ok("Insumo actualizado", inventoryService.update(id, request));
    }
}
