package com.example.fileplatform.service;

import com.example.fileplatform.dto.LoginRequest;
import com.example.fileplatform.dto.RegisterRequest;
import com.example.fileplatform.vo.LoginVO;

public interface AuthService {
    void register(RegisterRequest request);

    LoginVO login(LoginRequest request);
}
