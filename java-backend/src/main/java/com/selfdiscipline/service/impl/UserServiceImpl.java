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
        user.setClassName(user.getClassName() != null ? user.getClassName() : "未分班");
        user.setTotalScore(0);
        user.setContinuousDays(0);
        user.setMaxContinuousDays(0);

        save(user);
        return sanitize(user);
    }

    @Override
    public User login(String studentId, String password) {
        User user = findByStudentId(studentId);
        if (user == null) {
            // 未注册用户登录后自动注册
            user = autoRegister(studentId, password);
            return sanitize(user);
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        if (user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }

        return sanitize(user);
    }

    /**
     * 未注册用户首次登录时自动创建账号（默认学生角色）
     */
    private User autoRegister(String studentId, String password) {
        User user = new User();
        user.setStudentId(studentId);
        user.setName("同学" + (studentId.length() >= 4 ? studentId.substring(studentId.length() - 4) : studentId));
        user.setClassName("未分班");
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(0);
        user.setStatus(1);
        user.setTotalScore(0);
        user.setContinuousDays(0);
        user.setMaxContinuousDays(0);
        save(user);
        return user;
    }

    /**
     * 返回前清除密码字段，防止密码哈希泄露
     */
    private User sanitize(User user) {
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public User updateUserInfo(User user) {
        User existingUser = getById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 部分更新：仅覆盖请求中实际携带的字段，避免误清空（如仅改头像时抹掉姓名）
        if (user.getName() != null && !user.getName().trim().isEmpty()) {
            existingUser.setName(user.getName().trim());
        }
        if (user.getClassName() != null && !user.getClassName().trim().isEmpty()) {
            existingUser.setClassName(user.getClassName().trim());
        }
        if (user.getMajor() != null) {
            existingUser.setMajor(user.getMajor().trim());
        }
        if (user.getPhone() != null) {
            existingUser.setPhone(user.getPhone().trim());
        }
        if (user.getAvatarUrl() != null && !user.getAvatarUrl().trim().isEmpty()) {
            existingUser.setAvatarUrl(user.getAvatarUrl().trim());
        }

        updateById(existingUser);
        return sanitize(existingUser);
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