package com.spring.app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.dto.CommentCreateRequest;
import com.spring.app.dto.CommentResponse;
import com.spring.app.dto.CommentUpdateRequest;
import com.spring.app.exception.NotFoundException;
import com.spring.app.model.Comment;
import com.spring.app.repository.CommentRepository;
import com.spring.app.repository.PostRepository;

/**
 * Реализация {@link CommentService}.
 */
@Service
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentServiceImpl(CommentRepository commentRepository, PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    @Override
    public List<CommentResponse> getComments(Long postId) {
        return commentRepository.findByPostIdOrderByIdAsc(postId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public CommentResponse getComment(Long postId, Long commentId) {
        Comment comment = commentRepository.findByIdAndPostId(commentId, postId)
                .orElseThrow(() -> new NotFoundException(
                        "Комментарий id=" + commentId + " поста id=" + postId + " не найден"));
        return toResponse(comment);
    }

    @Override
    @Transactional
    public CommentResponse createComment(Long postId, CommentCreateRequest request) {
        if (!postRepository.existsById(postId)) {
            throw new NotFoundException("Пост с id=" + postId + " не найден");
        }

        Comment comment = Comment.builder()
                .text(request.text())
                .postId(postId)
                .build();

        return toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public CommentResponse updateComment(Long postId, Long commentId, CommentUpdateRequest request) {
        Comment existing = commentRepository.findByIdAndPostId(commentId, postId)
                .orElseThrow(() -> new NotFoundException(
                        "Комментарий id=" + commentId + " поста id=" + postId + " не найден"));

        existing.setText(request.text());
        return toResponse(commentRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteComment(Long postId, Long commentId) {
        Comment existing = commentRepository.findByIdAndPostId(commentId, postId)
                .orElseThrow(() -> new NotFoundException(
                        "Комментарий id=" + commentId + " поста id=" + postId + " не найден"));
        commentRepository.delete(existing);
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(comment.getId(), comment.getText(), comment.getPostId());
    }
}
