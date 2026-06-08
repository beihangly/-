package com.library.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.auth.dto.LoginDTO;
import com.library.auth.dto.LoginVO;
import com.library.auth.dto.RegisterDTO;
import com.library.auth.entity.User;
import com.library.auth.mapper.UserMapper;
import com.library.common.constant.SystemConstants;
import com.library.common.exception.BusinessException;
import com.library.common.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;

    /**
     * 用户注册
     */
    public void register(RegisterDTO dto) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        String role = dto.getRole();
        if (role == null || role.isEmpty()) role = SystemConstants.ROLE_READER;
        user.setRole(role);
        user.setStatus(1);
        userMapper.insert(user);
    }

    /**
     * 用户登录
     */
    public LoginVO login(LoginDTO dto) {
        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        // 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 生成 JWT
        String token = JwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 存 Redis（用于退出登录时失效），失败不阻塞登录
        try {
            redisTemplate.opsForValue().set("token:" + user.getId(), token, 7, TimeUnit.DAYS);
        } catch (Exception e) {
            // Redis 不可用时忽略
        }

        return new LoginVO(token, user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    /**
     * 退出登录
     */
    public void logout(Long userId) {
        try {
            redisTemplate.delete("token:" + userId);
        } catch (Exception e) {
            // Redis 不可用时忽略
        }
    }

    /**
     * 根据ID获取用户
     */
    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }
}
