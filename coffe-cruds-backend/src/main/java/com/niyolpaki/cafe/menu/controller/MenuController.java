package com.niyolpaki.cafe.menu.controller;

import com.niyolpaki.cafe.menu.dto.MenuDrinkRequest;
import com.niyolpaki.cafe.menu.dto.MenuDrinkView;
import com.niyolpaki.cafe.menu.service.MenuService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/coffeecore/menu")
public class MenuController {

    private final MenuService menuService;
    private final ResponseHandler responseHandler;

    public MenuController(MenuService menuService, ResponseHandler responseHandler) {
        this.menuService = menuService;
        this.responseHandler = responseHandler;
    }

    @GetMapping
    @PreAuthorize("@access.allow('CARTA')")
    public ResponseEntity<ApiEnvelope<List<MenuDrinkView>>> list(
            @RequestParam(defaultValue = "false") boolean availableOnly
    ) {
        return responseHandler.ok(menuService.list(availableOnly));
    }

    @PostMapping
    @PreAuthorize("@access.edit('CARTA')")
    public ResponseEntity<ApiEnvelope<MenuDrinkView>> create(@Valid @RequestBody MenuDrinkRequest request) {
        return responseHandler.ok("Bebida registrada", menuService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("@access.edit('CARTA')")
    public ResponseEntity<ApiEnvelope<MenuDrinkView>> update(
            @PathVariable Long id,
            @Valid @RequestBody MenuDrinkRequest request
    ) {
        return responseHandler.ok("Bebida actualizada", menuService.update(id, request));
    }
}
