package com.niyolpaki.cafe.menu.service;

import com.niyolpaki.cafe.menu.dto.MenuDrinkRequest;
import com.niyolpaki.cafe.menu.dto.MenuDrinkView;

import java.util.List;

public interface MenuService {
    List<MenuDrinkView> list(boolean onlyAvailable);
    MenuDrinkView create(MenuDrinkRequest request);
    MenuDrinkView update(Long id, MenuDrinkRequest request);
}
