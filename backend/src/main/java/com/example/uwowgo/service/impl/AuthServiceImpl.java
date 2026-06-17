package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.dto.AuthDto;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.AuthService;
import com.example.uwowgo.vo.AuthVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;

    @Override
    public AuthVo.LoginResponse login(AuthDto.LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
            .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        if (!user.getPassword().equals(request.password())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new BusinessException("当前用户已被禁用");
        }

        String token = "mock-" + user.getId() + "-" + System.currentTimeMillis();
        return new AuthVo.LoginResponse(
            user.getId(),
            user.getUsername(),
            user.getNickname(),
            user.getPhone(),
            user.getRole(),
            user.getStatus(),
            token
        );
    }
}
