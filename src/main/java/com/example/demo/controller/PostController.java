package com.example.demo.controller;

import com.example.demo.entity.Post;
import com.example.demo.entity.User;
import com.example.demo.service.PostService;
import com.example.demo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/posts")
public class PostController {
    private final PostService postService;
    private final UserService userService;

    public PostController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<Post>> getAllPosts() {
        List<Post> posts = postService.getAllPosts();
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Post> getPostById(@PathVariable Long id) {
        Optional<Post> post = postService.getPostById(id);
        return post.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Post post) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || authentication.getDetails() == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "未认证，无法创建文章");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
            Long userId = (Long) authentication.getDetails();
            Optional<User> author = userService.getById(userId);
            if (author.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "用户未找到");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
            post.setAuthor(userId);
            Post createdPost = postService.createPost(post);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdPost);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "创建文章失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePost(@PathVariable Long id, @RequestBody Post post) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || authentication.getDetails() == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "未认证，无法更新文章");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
            Long userId = (Long) authentication.getDetails();
            Optional<Post> existingPost = postService.getPostById(id);
            if (existingPost.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "文章未找到");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            if (!existingPost.get().getAuthorId().equals(userId)) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权修改此文章");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            Optional<Post> updatedPost = postService.updatePost(id, post);
            return ResponseEntity.ok(updatedPost.get());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "更新文章失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id) {
        try {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || authentication.getDetails() == null) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "未认证，无法删除文章");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
            
            Long userId = (Long) authentication.getDetails();
            Optional<Post> existingPost = postService.getPostById(id);
            if (existingPost.isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "文章未找到");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            if (!existingPost.get().getAuthorId().equals(userId)) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "无权删除此文章");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }
            
            boolean deleted = postService.deletePost(id);
            if (deleted) {
                Map<String, String> message = new HashMap<>();
                message.put("message", "文章删除成功");
                return ResponseEntity.ok(message);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "文章删除失败");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "删除文章失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}

