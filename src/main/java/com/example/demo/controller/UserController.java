package com.example.demo.controller;

import com.example.demo.entity.AuthRequest;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.util.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/users") // 所有请求路径前缀
public class UserController { 
    private final UserService userService;
    private final AuthenticationManager authManager;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtUtils jwtUtil;

    public UserController(UserService service, AuthenticationManager authManager, JwtUtils jwtUtil) {
        this.userService = service;
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
    }
    @PostMapping("/create")
    public ResponseEntity<String> createUser(@RequestBody User user) {
        try {
            user.setPassword(encoder.encode(user.getPassword()));
            userService.create(user);


            return ResponseEntity.ok("创建成功");
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("创建失败");
        }
    }
    @GetMapping("/{userId}")
    @PreAuthorize("#userId == authentication.details")
    public ResponseEntity<User> getById(@PathVariable Long userId) {


        Optional<User> user = userService.getById(userId);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    @GetMapping(params = "email")
    public ResponseEntity<User> getByEmail(@RequestParam String email) {
        Optional<User> user = userService.findByEmail(email);
        return user
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    @PutMapping("/{userId}")
    @PreAuthorize("#userId == authentication.details")
    public ResponseEntity<String> updateUser(
            @PathVariable Long userId,
            @RequestBody User updates) {
        Optional<User> cur = userService.getById(userId);
        if (cur.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body("用户未找到，更新失败");
        }

        User existing = cur.get();
        if (updates.getEmail() != null) {
            existing.setEmail(updates.getEmail());
        }
        if (updates.getUsername() != null) {
            existing.setUsername(updates.getUsername());
        }
        // update password
        if (updates.getPassword() != null) {
            existing.setPassword(encoder.encode(updates.getPassword()));
        }

        try {
            userService.update(existing);
            return ResponseEntity.ok("更新成功");
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("更新失败");
        }
    }
    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try{
            var auth = new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword());
            authManager.authenticate(auth);
            var userDetails = userService.loadUserByUsername(req.getUsername());
            Long userId = userService.findIdByName(req.getUsername());
            String token = jwtUtil.generateToken(userDetails, userId);
            Map<String, String> tokenMap = new HashMap<>();
            tokenMap.put("accessToken", token);
            return ResponseEntity.ok(tokenMap);
        }
        catch(BadCredentialsException e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户名或密码错误");
        }
    }

}