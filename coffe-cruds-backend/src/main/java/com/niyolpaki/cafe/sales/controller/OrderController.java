package com.niyolpaki.cafe.sales.controller;

import com.niyolpaki.cafe.sales.dto.CreateOrderRequest;
import com.niyolpaki.cafe.sales.dto.OrderView;
import com.niyolpaki.cafe.sales.service.OrderService;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/coffeecore/orders")
public class OrderController {

    private final OrderService orderService;
    private final ResponseHandler responseHandler;

    public OrderController(OrderService orderService, ResponseHandler responseHandler) {
        this.orderService = orderService;
        this.responseHandler = responseHandler;
    }

    @GetMapping
    @PreAuthorize("@access.allow('PEDIDOS')")
    public ResponseEntity<ApiEnvelope<List<OrderView>>> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return responseHandler.ok(orderService.list(from, to));
    }

    @PostMapping
    @PreAuthorize("@access.allow('PEDIDOS')")
    public ResponseEntity<ApiEnvelope<OrderView>> create(
            @Valid @RequestBody CreateOrderRequest request,
            @AuthenticationPrincipal UserDetails user
    ) {
        return responseHandler.ok("Orden generada", orderService.create(request, user.getUsername()));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("@access.edit('PEDIDOS')")
    public ResponseEntity<ApiEnvelope<OrderView>> cancel(@PathVariable Long id) {
        return responseHandler.ok("Orden cancelada", orderService.cancel(id));
    }
}
