package com.selfdiscipline.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.selfdiscipline.entity.User;
import com.selfdiscipline.mapper.UserMapper;
import com.selfdiscipline.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User findByStudentId(String studentId) {
        return baseMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User>()
                .eq("student_id", studentId));
    }

    @Override
    public User register(User user) {
        // 检查学号是否已存在
        User existingUser = findByStudentId(user.getStudentId());
        if (existingUser != null) {
            throw new RuntimeException("学号已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(0); // 默认学生角色
        user.setStatus(1); // 正常状态
        user.setTotalScore(0);
        user.setContinuousDays(0);
        user.setMaxContinuousDays(0);
        
        save(user);
        return user;
    }

    @Override
    public User login(String studentId, String password) {
        User user = findByStudentId(studentId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        
        return user;
    }

    @Override
    public User updateUserInfo(User user) {
        User existingUser = getById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 更新可修改的字段
        existingUser.setName(user.getName());
        existingUser.setClassName(user.getClassName());
        existingUser.setMajor(user.getMajor());
        existingUser.setPhone(user.getPhone());
        existingUser.setAvatarUrl(user.getAvatarUrl());
        
        updateById(existingUser);
        return existingUser;
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }
}