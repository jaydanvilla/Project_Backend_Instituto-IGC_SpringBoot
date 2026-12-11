package com.igc.backend.service.auth;

import com.igc.backend.dto.request.LoginRequest;
import com.igc.backend.dto.response.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}