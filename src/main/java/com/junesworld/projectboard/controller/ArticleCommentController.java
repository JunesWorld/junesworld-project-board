package com.junesworld.projectboard.controller;

import com.junesworld.projectboard.dto.UserAccountDto;
import com.junesworld.projectboard.dto.request.ArticleCommentRequest;
import com.junesworld.projectboard.dto.request.ArticleRequest;
import com.junesworld.projectboard.dto.security.BoardPrincipal;
import com.junesworld.projectboard.service.ArticleCommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequiredArgsConstructor
@RequestMapping("/comments")
@Controller
public class ArticleCommentController {

    private final ArticleCommentService articleCommentService;

    // 댓글은 이미 게시글에서 묶어서 보여준다.
    // ArticleController -> ArticleWithCommentsResponse
    // 추가, 삭제
    @PostMapping ("/new")
    public String postNewArticleComment(
            @AuthenticationPrincipal BoardPrincipal boardPrincipal,
            ArticleCommentRequest articleCommentRequest
    ) {
        // 인증정보
        articleCommentService.saveArticleComment(articleCommentRequest.toDto(boardPrincipal.toDto()));

        return "redirect:/articles/" + articleCommentRequest.articleId(); // 댓글 작성한 페이지로 redirection
    }

    @PostMapping ("/{commentId}/delete")
    public String deleteArticleComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal BoardPrincipal boardPrincipal,
            Long articleId
    ) {
        articleCommentService.deleteArticleComment(commentId, boardPrincipal.getUsername());

        return "redirect:/articles/" + articleId; // 댓글 작성한 페이지로 redirection
    }

}
