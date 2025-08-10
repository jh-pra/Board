package com.example.board.service;
import com.example.board.domain.Post;
import jakarta.transaction.Transactional;

import com.example.board.domain.Post;
import com.example.board.dto.PostDto;
import com.example.board.repository.PostRepository;
import com.example.board.domain.User;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.List;



@Service
@RequiredArgsConstructor

public class PostService {

    private final PostRepository postRepository;

    // 🔹 게시글 생성
    public void createPost(PostDto postDto, User user) {
        Post post = Post.builder()
                .title(postDto.getTitle())
                .content(postDto.getContent())
                .author(user)
                .createdAt(LocalDateTime.now())
                .build();
        postRepository.save(post);
    }

    // 🔹 게시글 조회 (읽기 용도)
    public Post getPost(Long postId) {
        return findPostByIdOrThrow(postId);
    }

    @Transactional
    public Post getPostWithViewIncrease(Long postId) {
        postRepository.incrementViewCount(postId); // 조회수 +1
        return findPostByIdOrThrow(postId);
    }

    // 🔹 게시글 수정
    @Transactional
    public void updatePost(Long postId, PostDto postDto, User currentUser) {
        Post post = findPostByIdOrThrow(postId);

        // 권한 체크
        if (!post.getAuthor().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("작성자만 게시글을 수정할 수 있습니다.");
        }

        // 수정
        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        post.setUpdatedAt(LocalDateTime.now());
        postRepository.save(post);
        // save 생략 가능 (JPA Dirty Checking)
    }

    // 🔹 게시글 삭제
    @Transactional
    public void deletePost(Long postId, User currentUser) {
        Post post = findPostByIdOrThrow(postId);

        // 권한 체크
        if (!post.getAuthor().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("작성자만 게시글을 삭제할 수 있습니다.");
        }

        postRepository.delete(post);
    }

    // 🔹 전체 게시글 조회
    public List<Post> listPosts() {
        return postRepository.findAll();
    }

    // 🔹 내부 재사용용 헬퍼 메서드
    private Post findPostByIdOrThrow(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("게시글이 존재하지 않습니다."));
    }

    public PostDto findById(Long id, User currentUser) {
        Post post = findPostByIdOrThrow(id);

        if (!post.getAuthor().getId().equals(currentUser.getId())) {
            throw new IllegalStateException("작성자만 게시글을 수정할 수 있습니다.");
        }

        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setAuthorId(post.getAuthor().getId());

        return dto;
    }

    public PostDto findById(Long id) {
        Post post = findPostByIdOrThrow(id);

        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setAuthorId(post.getAuthor().getId());  // 작성자 ID 세팅

        return dto;
    }

}