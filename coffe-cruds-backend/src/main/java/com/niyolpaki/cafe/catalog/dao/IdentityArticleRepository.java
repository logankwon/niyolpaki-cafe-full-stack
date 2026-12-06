package com.niyolpaki.cafe.catalog.dao;

import com.niyolpaki.cafe.catalog.entity.IdentityArticle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IdentityArticleRepository extends JpaRepository<IdentityArticle, Long> {
    List<IdentityArticle> findAllByOrderByCategoryAscTitleAsc();
}
