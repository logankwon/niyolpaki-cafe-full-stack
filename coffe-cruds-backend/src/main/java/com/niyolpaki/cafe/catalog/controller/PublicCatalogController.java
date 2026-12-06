package com.niyolpaki.cafe.catalog.controller;

import com.niyolpaki.cafe.catalog.dto.FoodView;
import com.niyolpaki.cafe.catalog.dto.IdentityView;
import com.niyolpaki.cafe.catalog.dto.ProductView;
import com.niyolpaki.cafe.catalog.dto.SpecialtyView;
import com.niyolpaki.cafe.catalog.service.CatalogService;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/coffeecore/public")
public class PublicCatalogController {

    private final CatalogService catalogService;
    private final ResponseHandler responseHandler;

    public PublicCatalogController(CatalogService catalogService, ResponseHandler responseHandler) {
        this.catalogService = catalogService;
        this.responseHandler = responseHandler;
    }

    @GetMapping("/specialty")
    public ResponseEntity<ApiEnvelope<List<SpecialtyView>>> specialty() {
        return responseHandler.ok(catalogService.specialties());
    }

    @GetMapping("/foods")
    public ResponseEntity<ApiEnvelope<List<FoodView>>> foods() {
        return responseHandler.ok(catalogService.foods());
    }

    @GetMapping("/products")
    public ResponseEntity<ApiEnvelope<List<ProductView>>> products() {
        return responseHandler.ok(catalogService.products());
    }

    @GetMapping("/identity")
    public ResponseEntity<ApiEnvelope<List<IdentityView>>> identity() {
        return responseHandler.ok(catalogService.identity());
    }
}
