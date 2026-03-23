package com.enterprise.inventory.domain.port.in;

import com.enterprise.inventory.application.dto.LoginRequest;
import com.enterprise.inventory.application.dto.LoginResponse;
import com.enterprise.inventory.application.dto.RegisterRequest;

public interface AuthUseCase {
    LoginResponse login(LoginRequest request);
    LoginResponse register(RegisterRequest request);
    boolean validateToken(String token);
}
