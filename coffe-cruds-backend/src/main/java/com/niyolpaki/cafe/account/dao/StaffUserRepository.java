package com.niyolpaki.cafe.account.dao;

import com.niyolpaki.cafe.account.entity.StaffUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StaffUserRepository extends JpaRepository<StaffUser, Long> {

    Optional<StaffUser> findByUsernameAndActiveTrue(String username);

    boolean existsByUsername(String username);

    List<StaffUser> findAllByOrderByActiveDescFullNameAsc();
}
