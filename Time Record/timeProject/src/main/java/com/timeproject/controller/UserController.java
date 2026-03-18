package com.timeproject.controller;

import com.timeproject.entity.User;
import com.timeproject.model.Response;
import com.timeproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/{userId}")
    public ResponseEntity<Response<User>> getUserByUserId(@PathVariable String userId) {
        User user = userService.getUserByUserId(userId);
        return ResponseEntity.ok(Response.success("获取用户信息成功", user));
    }

    @PostMapping
    public ResponseEntity<Response<User>> createUser(@RequestBody User user) {
        User createdUser = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(Response.success("创建用户成功", createdUser));
    }

    @PutMapping
    public ResponseEntity<Response<User>> updateUser(@RequestBody User user) {
        User updatedUser = userService.updateUser(user);
        return ResponseEntity.ok(Response.success("更新用户信息成功", updatedUser));
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Response<User>> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(Response.success("获取用户信息成功", user));
    }
    
    @PostMapping("/login")
    public ResponseEntity<Response<User>> login(@RequestHeader(required = false) String userid, 
                                               @RequestHeader(required = false) String userId, 
                                               @RequestHeader String password) {
        // 优先使用userid，如果不存在则使用userId
        String finalUserId = (userid != null) ? userid : userId;
        
        // 检查用户ID是否为空
        if (finalUserId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Response.error("用户ID不能为空", 400));
        }
        
        boolean isLoginSuccess = userService.login(finalUserId, password);
        if (isLoginSuccess) {
            User user = userService.getUserByUserId(finalUserId);
            // 不返回密码给前端
            user.setPassword(null);
            return ResponseEntity.ok(Response.success("登录成功", user));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Response.error("用户名或密码错误", 401));
        }
    }
}