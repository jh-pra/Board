package com.example.board.controller;

import com.example.board.domain.CustomUserDetails;
import com.example.board.domain.Post;
import com.example.board.dto.PostDto;
import com.example.board.service.PostService;
import com.example.board.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.web.csrf.CsrfToken;
import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequiredArgsConstructor

public class PostController {
    private final PostService postService;


    @GetMapping("/posts")
    public String listPosts(Model model) {
        // 게시글 목록을 가져와서 모델에 추가하여 뷰로 전달
        model.addAttribute("posts", postService.listPosts());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        model.addAttribute("loginUsername", username);
        //model상자에 posts라는 이름으로 postService.listPost()형식
        return "posts/list";  // 게시글 목록 페이지
    }

    @GetMapping("/posts/new")
    public String createPostForm(Model model) {
        model.addAttribute("postDto", new PostDto());
        return "posts/create";  // 게시글 작성 페이지
    }

    @PostMapping("/posts")
    public String createPost(@ModelAttribute PostDto postDto, @AuthenticationPrincipal CustomUserDetails customUserDetails) {
        if (customUserDetails == null) {
            throw new IllegalStateException("로그인된 사용자만 게시글을 작성할 수 있습니다.");
        }
        System.out.println("Logged-in user: " + customUserDetails.getUsername());

        User user = customUserDetails.getUser(); // ← 여기가 진짜 로그인 사용자 엔티티
        postService.createPost(postDto, user);
        return "redirect:/posts";
    }

    @GetMapping("/posts/{id}")
    public String viewPost(@PathVariable Long id, Model model) {
        model.addAttribute("post", postService.getPostWithViewIncrease(id));
        return "posts/view";
    }


    @GetMapping("/posts/{id}/edit")
    public String editPostForm(@PathVariable Long id,
                               Model model,
                               @AuthenticationPrincipal CustomUserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        try {
            PostDto postDto = postService.findById(id, userDetails.getUser());
            model.addAttribute("postDto", postDto);

            // CSRF 토큰 수동 추가 (필요한 경우)
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
                model.addAttribute("_csrf", csrfToken);
            }

            return "posts/edit";

        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/posts";
        }
    }




    @PutMapping("/posts/{id}")
    public String updatePost(@PathVariable Long id,
                             @ModelAttribute PostDto postDto,
                             @AuthenticationPrincipal CustomUserDetails customUserDetails,
                             RedirectAttributes redirectAttributes) {
        try {
            postService.updatePost(id, postDto, customUserDetails.getUser());
            return "redirect:/posts/" + id;
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/posts";
        }
    }



        @DeleteMapping("/posts/{id}")
        public String deletePost (@PathVariable Long id,
                @AuthenticationPrincipal CustomUserDetails customUserDetails,
                RedirectAttributes redirectAttributes){
            Post post = postService.getPost(id);

            if (post == null || !post.getAuthor().getId().equals(customUserDetails.getUser().getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "작성자만 삭제할 수 있습니다.");
                return "redirect:/posts";
            }


            postService.deletePost(id, customUserDetails.getUser());
            redirectAttributes.addFlashAttribute("successMessage", "게시글이 성공적으로 삭제되었습니다.");
            return "redirect:/posts";
        }


    }
