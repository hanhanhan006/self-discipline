package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.User;
import com.selfdiscipline.service.UserService;
import com.selfdiscipline.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String BLACKLIST_KEY_PREFIX = "auth:blacklist:";

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginForm) {
        String studentId = loginForm.get("studentId");
        String password = loginForm.get("password");
        if (!StringUtils.hasText(studentId) || !StringUtils.hasText(password)) {
            return Result.error("学号和密码不能为空");
        }
        try {
            User user = userService.login(studentId, password);

            // 生成JWT token（user 已在服务层脱敏，不含密码）
            String token = jwtUtil.generateToken(user.getId(), user.getStudentId(), user.getRole());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);

            return Result.success("登录成功", data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        if (user == null || !StringUtils.hasText(user.getStudentId()) || !StringUtils.hasText(user.getPassword())) {
            return Result.error("学号和密码不能为空");
        }
        try {
            User registeredUser = userService.register(user);
            return Result.success("注册成功", registeredUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            try {
                Claims claims = jwtUtil.parseToken(token);
                // 剩余有效期（毫秒），黑名单 TTL 与 token 生命周期对齐
                long remainingMillis = claims.getExpiration().getTime() - System.currentTimeMillis();
                if (remainingMillis > 0) {
                    stringRedisTemplate.opsForValue().set(
                            BLACKLIST_KEY_PREFIX + token, "1", remainingMillis, TimeUnit.MILLISECONDS);
                }
            } catch (Exception ignored) {
                // token 已过期或非法，无需加入黑名单
            }
        }
        return Result.success("退出成功", null);
    }
}
