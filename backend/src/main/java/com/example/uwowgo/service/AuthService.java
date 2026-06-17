package com.example.uwowgo.service;

import com.example.uwowgo.dto.AuthDto;
import com.example.uwowgo.vo.AuthVo;

public interface AuthService {
    AuthVo.LoginResponse login(AuthDto.LoginRequest request);
}
