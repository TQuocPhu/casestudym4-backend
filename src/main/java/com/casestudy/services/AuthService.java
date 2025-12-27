package com.casestudy.services;

import com.casestudy.domain.USER_ROLE;
import com.casestudy.request.LoginRequest;
import com.casestudy.response.AuthResponse;
import com.casestudy.request.SignupRequest;

public interface AuthService {

    String createUser(SignupRequest request) throws Exception;

    void sentLoginOtp(String email, USER_ROLE role) throws Exception;

    AuthResponse loginOtp(LoginRequest request) throws Exception;
}
