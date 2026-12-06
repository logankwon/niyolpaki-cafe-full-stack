package com.niyolpaki.cafe.account.dto;

public record IssuedSession(SessionProfile profile, String accessToken, String refreshToken) {
}
