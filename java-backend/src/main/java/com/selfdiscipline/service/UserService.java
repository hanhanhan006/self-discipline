package com.selfdiscipline.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.selfdiscipline.entity.User;

public interface UserService extends IService<User> {
    User findByStudentId(String studentId);
    User register(User user);
    User login(String studentId, String password);
    User updateUserInfo(User user);
    boolean changePassword(Long userId, String oldPassword, String newPassword);
}