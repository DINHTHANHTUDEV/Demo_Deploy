package com.example.demo.controller.admin;

import com.example.demo.dto.article.ArticleDetailDTO;
import com.example.demo.dto.article.ArticleSummaryDTO;
import com.example.demo.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles") // Endpoint chung cho articles
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    // API Endpoint: GET /api/articles
    // Lấy danh sách bài viết đã publish (phân trang)
    @GetMapping
    public ResponseEntity<Page<ArticleSummaryDTO>> getPublishedArticles(
            @PageableDefault(size = 10, sort = "publishedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ArticleSummaryDTO> articlePage = articleService.getPublishedArticles(pageable);
        return ResponseEntity.ok(articlePage);
    }

    // API Endpoint: GET /api/articles/{slug}
    // Lấy chi tiết bài viết đã publish theo slug
    @GetMapping("/{slug}")
    public ResponseEntity<ArticleDetailDTO> getPublishedArticleBySlug(@PathVariable String slug) {
        ArticleDetailDTO article = articleService.getPublishedArticleBySlug(slug);
        return ResponseEntity.ok(article);
    }

    // API Endpoint: POST /api/articles
    // Tạo bài viết mới (cần đăng nhập)
//    @PostMapping
//    @PreAuthorize("isAuthenticated()") // Chỉ user đã đăng nhập mới được tạo
//    public ResponseEntity<ArticleDetailDTO> createArticle(
//            @Valid @RequestBody CreateArticleRequestDTO articleRequest,
//            Authentication authentication) {
//
//        String username = authentication.getName();
//        ArticleDetailDTO createdArticle = articleService.createArticle(articleRequest, username);
//        // Trả về 201 Created và chi tiết bài viết vừa tạo
//        return ResponseEntity.status(HttpStatus.CREATED).body(createdArticle);
//    }
//
//    // (Admin) Các endpoints khác: PUT /articles/{id}/publish, PUT /articles/{id}, DELETE /articles/{id}, GET /admin/articles ...
}