package com.niyolpaki.cafe.menu.dao;

import com.niyolpaki.cafe.menu.entity.MenuDrink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuDrinkRepository extends JpaRepository<MenuDrink, Long> {
    List<MenuDrink> findAllByOrderByCategoryAscNameAsc();
    List<MenuDrink> findByAvailableTrueOrderByCategoryAscNameAsc();
}
