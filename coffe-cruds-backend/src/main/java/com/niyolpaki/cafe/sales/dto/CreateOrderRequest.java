package com.niyolpaki.cafe.sales.dto;

import com.niyolpaki.cafe.sales.entity.OrderLineKind;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank String paymentMethod,
        @NotEmpty @Valid List<LineRequest> lines
) {
    public record LineRequest(
            @NotNull OrderLineKind kind,
            @NotNull Long itemId,
            @Min(1) int quantity
    ) {
    }
}
