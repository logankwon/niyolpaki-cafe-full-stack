package com.niyolpaki.cafe.config;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "app.finance")
public record FinanceProperties(
        @NotNull @DecimalMin("0.0") BigDecimal taxRate
) {
}
