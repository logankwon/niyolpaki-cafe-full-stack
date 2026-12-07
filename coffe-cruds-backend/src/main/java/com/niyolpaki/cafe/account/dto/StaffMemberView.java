package com.niyolpaki.cafe.account.dto;

import com.niyolpaki.cafe.account.entity.StaffRole;

public record StaffMemberView(
        Long id,
        String username,
        String fullName,
        StaffRole role,
        boolean active
) {
}
