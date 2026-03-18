package com.timeproject.service;

import com.timeproject.entity.User;
import com.timeproject.exception.ResourceNotFoundException;
import com.timeproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public User getUserByUserId(String userId) {
        User user = userRepository.findByUserId(userId);
        if (user == null) {
            throw new ResourceNotFoundException("用户不存在，时光号: " + userId);
        }
        return user;
    }

    public User createUser(User user) {
        // 检查用户输入的userId是否唯一
        if (user.getUserId() == null || user.getUserId().isEmpty()) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        
        if (userRepository.findByUserId(user.getUserId()) != null) {
            throw new IllegalArgumentException("用户ID已存在: " + user.getUserId());
        }
        
        // 加密密码
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        return userRepository.save(user);
    }

    public User updateUser(User user) {
        // 检查用户是否存在（通过userId查询）
        User existingUser = userRepository.findByUserId(user.getUserId());
        if (existingUser == null) {
            throw new ResourceNotFoundException("用户不存在，用户ID: " + user.getUserId());
        }
        
        // 保留原有的id和userId，只更新其他字段
        user.setId(existingUser.getId());
        
        // 如果更新密码，需要重新加密
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // 如果没有提供密码，保持原有密码
            user.setPassword(existingUser.getPassword());
        }
        
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在，ID: " + id));
    }
    
    public boolean login(String userId, String password) {
        // 检查用户ID是否为空
        if (userId == null || password == null) {
            return false;
        }
        User user = userRepository.findByUserId(userId);
        if (user == null) {
            return false;
        }
        return passwordEncoder.matches(password, user.getPassword());
    }
}