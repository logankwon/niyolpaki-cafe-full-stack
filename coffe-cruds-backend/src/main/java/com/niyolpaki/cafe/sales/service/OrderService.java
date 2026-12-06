package com.niyolpaki.cafe.sales.service;

import com.niyolpaki.cafe.sales.dto.CreateOrderRequest;
import com.niyolpaki.cafe.sales.dto.OrderView;

import java.time.LocalDate;
import java.util.List;

public interface OrderService {
    OrderView create(CreateOrderRequest request, String staffUsername);
    List<OrderView> list(LocalDate from, LocalDate to);
    OrderView cancel(Long id);
}
