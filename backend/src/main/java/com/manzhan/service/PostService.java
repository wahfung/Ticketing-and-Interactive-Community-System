package com.manzhan.service;

import com.manzhan.entity.Post;
import com.manzhan.entity.Comment;
import com.manzhan.entity.User;
import com.manzhan.repository.PostRepository;
import com.manzhan.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    
    public List<Post> findAll() {
        return postRepository.findAllByOrderByCreatedAtDesc();
    }
    
    public List<Post> findByCategory(String category) {
        return postRepository.findByCategoryOrderByCreatedAtDesc(category);
    }
    
    public List<Post> findByUserId(Long userId) {
        return postRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    public Optional<Post> findById(Long id) {
        return postRepository.findById(id);
    }
    
    public Post save(Post post) {
        return postRepository.save(post);
    }
    
    public Post incrementView(Long id) {
        Post post = postRepository.findById(id).orElseThrow();
        post.setViewCount(post.getViewCount() + 1);
        return postRepository.save(post);
    }
    
    public Post toggleLike(Long id) {
        Post post = postRepository.findById(id).orElseThrow();
        post.setLikeCount(post.getLikeCount() + 1);
        return postRepository.save(post);
    }
    
    public List<Comment> getComments(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId);
    }
    
    public Comment addComment(Post post, User user, String content) {
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(content);
        Comment saved = commentRepository.save(comment);
        post.setCommentCount(post.getCommentCount() + 1);
        postRepository.save(post);
        return saved;
    }
}
