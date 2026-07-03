package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.User;
import com.selfdiscipline.service.UserService;
import com.selfdiscipline.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginForm) {
        try {
            User user = userService.login(loginForm.get("studentId"), loginForm.get("password"));
            
            // 生成JWT token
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
        try {
            User registeredUser = userService.register(user);
            return Result.success("注册成功", registeredUser);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}