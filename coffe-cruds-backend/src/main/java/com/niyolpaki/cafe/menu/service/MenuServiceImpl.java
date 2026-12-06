package com.niyolpaki.cafe.menu.service;

import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.menu.dao.MenuDrinkRepository;
import com.niyolpaki.cafe.menu.dto.MenuDrinkRequest;
import com.niyolpaki.cafe.menu.dto.MenuDrinkView;
import com.niyolpaki.cafe.menu.entity.MenuDrink;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MenuServiceImpl implements MenuService {

    private final MenuDrinkRepository menuDrinkRepository;

    public MenuServiceImpl(MenuDrinkRepository menuDrinkRepository) {
        this.menuDrinkRepository = menuDrinkRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuDrinkView> list(boolean onlyAvailable) {
        List<MenuDrink> drinks = onlyAvailable
                ? menuDrinkRepository.findByAvailableTrueOrderByCategoryAscNameAsc()
                : menuDrinkRepository.findAllByOrderByCategoryAscNameAsc();
        return drinks.stream().map(this::toView).toList();
    }

    @Override
    @Transactional
    public MenuDrinkView create(MenuDrinkRequest request) {
        MenuDrink drink = new MenuDrink();
        apply(drink, request);
        return toView(menuDrinkRepository.save(drink));
    }

    @Override
    @Transactional
    public MenuDrinkView update(Long id, MenuDrinkRequest request) {
        MenuDrink drink = menuDrinkRepository.findById(id)
                .orElseThrow(() -> new HandledException("BEBIDA_NO_ENCONTRADA", "La bebida no existe"));
        apply(drink, request);
        return toView(drink);
    }

    private void apply(MenuDrink drink, MenuDrinkRequest request) {
        drink.setName(request.name().trim());
        drink.setCategory(request.category());
        drink.setDescription(request.description().trim());
        drink.setPrice(request.price());
        drink.setAvailable(request.available());
    }

    private MenuDrinkView toView(MenuDrink drink) {
        return new MenuDrinkView(
                drink.getId(),
                drink.getName(),
                drink.getCategory().name(),
                drink.getCategory().getLabel(),
                drink.getDescription(),
                drink.getPrice(),
                drink.isAvailable()
        );
    }
}
