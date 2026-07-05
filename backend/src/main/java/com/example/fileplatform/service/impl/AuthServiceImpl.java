package com.example.fileplatform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fileplatform.common.BizException;
import com.example.fileplatform.dto.LoginRequest;
import com.example.fileplatform.dto.RegisterRequest;
import com.example.fileplatform.entity.User;
import com.example.fileplatform.enums.UserRole;
import com.example.fileplatform.mapper.UserMapper;
import com.example.fileplatform.security.JwtTokenProvider;
import com.example.fileplatform.service.AuthService;
import com.example.fileplatform.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
        if (count > 0) {
            throw new BizException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);
        user.setEnabled(1);
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.username()));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (user.getEnabled() == null || user.getEnabled() == 0) {
            throw new BizException(403, "用户已禁用");
        }
        String token = jwtTokenProvider.createToken(user.getId(), user.getUsername(), user.getRole().name());
        return new LoginVO(token, user.getId(), user.getUsername(), user.getRole().name());
    }
}
