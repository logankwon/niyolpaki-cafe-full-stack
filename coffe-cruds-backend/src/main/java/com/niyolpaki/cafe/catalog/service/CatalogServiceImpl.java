package com.niyolpaki.cafe.catalog.service;

import com.niyolpaki.cafe.catalog.dao.ComplementaryProductRepository;
import com.niyolpaki.cafe.catalog.dao.FoodItemRepository;
import com.niyolpaki.cafe.catalog.dao.IdentityArticleRepository;
import com.niyolpaki.cafe.catalog.dao.SpecialtyCoffeeRepository;
import com.niyolpaki.cafe.catalog.dto.FoodView;
import com.niyolpaki.cafe.catalog.dto.IdentityView;
import com.niyolpaki.cafe.catalog.dto.ProductView;
import com.niyolpaki.cafe.catalog.dto.SpecialtyView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {

    private final SpecialtyCoffeeRepository specialtyCoffeeRepository;
    private final FoodItemRepository foodItemRepository;
    private final ComplementaryProductRepository complementaryProductRepository;
    private final IdentityArticleRepository identityArticleRepository;

    public CatalogServiceImpl(
            SpecialtyCoffeeRepository specialtyCoffeeRepository,
            FoodItemRepository foodItemRepository,
            ComplementaryProductRepository complementaryProductRepository,
            IdentityArticleRepository identityArticleRepository
    ) {
        this.specialtyCoffeeRepository = specialtyCoffeeRepository;
        this.foodItemRepository = foodItemRepository;
        this.complementaryProductRepository = complementaryProductRepository;
        this.identityArticleRepository = identityArticleRepository;
    }

    @Override
    public List<SpecialtyView> specialties() {
        return specialtyCoffeeRepository.findByAvailableTrueOrderByCategoryAscNameAsc().stream()
                .map(item -> new SpecialtyView(
                        item.getId(),
                        item.getName(),
                        item.getCategory().name(),
                        item.getCategory().getLabel(),
                        item.getRegion(),
                        item.getDescription(),
                        item.getTastingNotes(),
                        item.getPrice(),
                        item.isAvailable()
                ))
                .toList();
    }

    @Override
    public List<FoodView> foods() {
        return foodItemRepository.findByAvailableTrueOrderByCategoryAscNameAsc().stream()
                .map(item -> new FoodView(
                        item.getId(),
                        item.getName(),
                        item.getCategory().name(),
                        item.getCategory().getLabel(),
                        item.getDescription(),
                        item.getPairsWith(),
                        item.getPrice(),
                        item.isAvailable()
                ))
                .toList();
    }

    @Override
    public List<ProductView> products() {
        return complementaryProductRepository.findByAvailableTrueOrderByCategoryAscNameAsc().stream()
                .map(item -> new ProductView(
                        item.getId(),
                        item.getName(),
                        item.getCategory().name(),
                        item.getCategory().getLabel(),
                        item.getDescription(),
                        item.getPrice(),
                        item.isAvailable()
                ))
                .toList();
    }

    @Override
    public List<IdentityView> identity() {
        return identityArticleRepository.findAllByOrderByCategoryAscTitleAsc().stream()
                .map(item -> new IdentityView(
                        item.getId(),
                        item.getTitle(),
                        item.getCategory().name(),
                        item.getCategory().getLabel(),
                        item.getRegion(),
                        item.getSummary(),
                        item.getBody()
                ))
                .toList();
    }
}
