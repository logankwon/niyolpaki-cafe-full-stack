package com.niyolpaki.cafe.supplies.controller;

import com.niyolpaki.cafe.supplies.dto.PreparationMaterialRequest;
import com.niyolpaki.cafe.supplies.dto.PreparationMaterialView;
import com.niyolpaki.cafe.supplies.dto.SupplyPurchaseRequest;
import com.niyolpaki.cafe.supplies.dto.SupplyPurchaseView;
import com.niyolpaki.cafe.supplies.service.SupplyService;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/coffeecore/supplies")
public class SupplyController {

    private final SupplyService supplyService;
    private final ResponseHandler responseHandler;

    public SupplyController(SupplyService supplyService, ResponseHandler responseHandler) {
        this.supplyService = supplyService;
        this.responseHandler = responseHandler;
    }

    @GetMapping("/purchases")
    @PreAuthorize("@access.allow('INSUMOS')")
    public ResponseEntity<ApiEnvelope<List<SupplyPurchaseView>>> purchases() {
        return responseHandler.ok(supplyService.listPurchases());
    }

    @PostMapping("/purchases")
    @PreAuthorize("@access.edit('INSUMOS')")
    public ResponseEntity<ApiEnvelope<SupplyPurchaseView>> createPurchase(@Valid @RequestBody SupplyPurchaseRequest request) {
        return responseHandler.ok("Compra registrada", supplyService.createPurchase(request));
    }

    @PutMapping("/purchases/{id}")
    @PreAuthorize("@access.edit('INSUMOS')")
    public ResponseEntity<ApiEnvelope<SupplyPurchaseView>> updatePurchase(
            @PathVariable Long id,
            @Valid @RequestBody SupplyPurchaseRequest request
    ) {
        return responseHandler.ok("Compra actualizada", supplyService.updatePurchase(id, request));
    }

    @DeleteMapping("/purchases/{id}")
    @PreAuthorize("@access.edit('INSUMOS')")
    public ResponseEntity<ApiEnvelope<Void>> deletePurchase(@PathVariable Long id) {
        supplyService.deletePurchase(id);
        return responseHandler.ok("Compra eliminada", null);
    }

    @GetMapping("/materials")
    @PreAuthorize("@access.allow('INSUMOS')")
    public ResponseEntity<ApiEnvelope<List<PreparationMaterialView>>> materials() {
        return responseHandler.ok(supplyService.listMaterials());
    }

    @PostMapping("/materials")
    @PreAuthorize("@access.edit('INSUMOS')")
    public ResponseEntity<ApiEnvelope<PreparationMaterialView>> createMaterial(
            @Valid @RequestBody PreparationMaterialRequest request
    ) {
        return responseHandler.ok("Material registrado", supplyService.createMaterial(request));
    }

    @PutMapping("/materials/{id}")
    @PreAuthorize("@access.edit('INSUMOS')")
    public ResponseEntity<ApiEnvelope<PreparationMaterialView>> updateMaterial(
            @PathVariable Long id,
            @Valid @RequestBody PreparationMaterialRequest request
    ) {
        return responseHandler.ok("Material actualizado", supplyService.updateMaterial(id, request));
    }

    @DeleteMapping("/materials/{id}")
    @PreAuthorize("@access.edit('INSUMOS')")
    public ResponseEntity<ApiEnvelope<Void>> deleteMaterial(@PathVariable Long id) {
        supplyService.deleteMaterial(id);
        return responseHandler.ok("Material eliminado", null);
    }
}
