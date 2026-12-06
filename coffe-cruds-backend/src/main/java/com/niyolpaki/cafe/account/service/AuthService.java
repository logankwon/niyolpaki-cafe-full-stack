package com.niyolpaki.cafe.account.service;

import com.niyolpaki.cafe.account.dto.IssuedSession;
import com.niyolpaki.cafe.account.dto.LoginRequest;
import com.niyolpaki.cafe.account.dto.SessionProfile;

public interface AuthService {

    IssuedSession login(LoginRequest request);

    IssuedSession refresh(String refreshToken);

    SessionProfile profile(String username);
}
