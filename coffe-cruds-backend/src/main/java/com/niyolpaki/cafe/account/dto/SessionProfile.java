package com.niyolpaki.cafe.account.dto;

import java.util.List;

public record SessionProfile(
        String username,
        String fullName,
        String role,
        List<String> modules,
        List<String> editable
) {
}
