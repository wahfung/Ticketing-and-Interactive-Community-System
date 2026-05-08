package com.manzhan.controller;

import com.manzhan.entity.Post;
import com.manzhan.entity.Comment;
import com.manzhan.entity.User;
import com.manzhan.service.PostService;
import com.manzhan.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;
    private final UserService userService;
    
    @GetMapping
    public ResponseEntity<List<Post>> getAll() {
        return ResponseEntity.ok(postService.findAll());
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Post>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(postService.findByCategory(category));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Post> getById(@PathVariable Long id) {
        postService.incrementView(id);
        return postService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createPost(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            User user = userService.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Post post = new Post();
            post.setUser(user);
            post.setTitle(request.get("title").toString());
            post.setContent(request.get("content").toString());
            post.setCategory(request.getOrDefault("category", "讨论").toString());
            if (request.get("images") != null) {
                post.setImages(request.get("images").toString());
            }
            
            Post saved = postService.save(post);
            return ResponseEntity.ok(Map.of("success", true, "post", saved));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<Post> likePost(@PathVariable Long id) {
        return ResponseEntity.ok(postService.toggleLike(id));
    }
    
    @GetMapping("/{id}/comments")
    public ResponseEntity<List<Comment>> getComments(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getComments(id));
    }
    
    @PostMapping("/{id}/comments")
    public ResponseEntity<?> addComment(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            User user = userService.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
            Post post = postService.findById(id).orElseThrow(() -> new RuntimeException("帖子不存在"));
            
            Comment comment = postService.addComment(post, user, request.get("content").toString());
            return ResponseEntity.ok(Map.of("success", true, "comment", comment));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
