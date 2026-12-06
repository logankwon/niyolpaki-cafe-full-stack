package com.niyolpaki.cafe.catalog.service;

import com.niyolpaki.cafe.catalog.dto.FoodView;
import com.niyolpaki.cafe.catalog.dto.IdentityView;
import com.niyolpaki.cafe.catalog.dto.ProductView;
import com.niyolpaki.cafe.catalog.dto.SpecialtyView;

import java.util.List;

public interface CatalogService {
    List<SpecialtyView> specialties();
    List<FoodView> foods();
    List<ProductView> products();
    List<IdentityView> identity();
}
