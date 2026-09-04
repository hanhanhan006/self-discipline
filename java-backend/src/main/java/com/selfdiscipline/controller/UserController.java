package com.selfdiscipline.controller;

import com.selfdiscipline.common.Result;
import com.selfdiscipline.entity.User;
import com.selfdiscipline.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public Result getUserInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 清空密码
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/update")
    public Result updateUserInfo(@RequestBody User user) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        user.setId(userId);
        User updatedUser = userService.updateUserInfo(user);
        updatedUser.setPassword(null);
        
        return Result.success("更新成功", updatedUser);
    }

    @PostMapping("/change-password")
    public Result changePassword(@RequestBody Map<String, String> passwordForm) {
        String oldPassword = passwordForm.get("oldPassword");
        String newPassword = passwordForm.get("newPassword");
        if (!org.springframework.util.StringUtils.hasText(oldPassword)
                || !org.springframework.util.StringUtils.hasText(newPassword)) {
            return Result.error("原密码和新密码不能为空");
        }
        if (newPassword.length() < 6) {
            return Result.error("新密码长度不能少于6位");
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();

        boolean success = userService.changePassword(userId, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        } else {
            return Result.error("密码修改失败");
        }
    }

    @GetMapping("/stats")
    public Result getUserStats() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 返回用户统计数据
        return Result.success(Map.of(
            "totalScore", user.getTotalScore(),
            "continuousDays", user.getContinuousDays(),
            "maxContinuousDays", user.getMaxContinuousDays()
        ));
    }
}