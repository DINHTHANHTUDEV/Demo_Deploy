
package com.example.demo.service.impl;

import com.example.demo.dto.article.ArticleCreateUpdateDTO;
import com.example.demo.dto.article.ArticleDetailDTO;
import com.example.demo.dto.article.ArticleSummaryDTO;
import com.example.demo.entity.Article;
import com.example.demo.entity.User;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ArticleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.specification.ArticleSpecifications; 
import com.example.demo.service.ArticleService;
import com.github.slugify.Slugify; 
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DataIntegrityViolationException; 
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification; 
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service 
@RequiredArgsConstructor 
@Transactional 
public class ArticleServiceImpl implements ArticleService {

    private static final Logger logger = LoggerFactory.getLogger(ArticleServiceImpl.class);
    private static final Slugify slugify = Slugify.builder().build(); 

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository; 

    

    
    @Override
    @Transactional(readOnly = true)
    public Page<ArticleSummaryDTO> getPublishedArticles(Pageable pageable) {
        logger.info("Fetching published articles with pageable: {}", pageable);
        
        Page<Article> articlePage = articleRepository.findByIsPublishedTrue(pageable);
        
        return articlePage.map(this::mapToArticleSummaryDTO);
    }

    
    @Override
    @Transactional(readOnly = true)
    public ArticleDetailDTO getPublishedArticleBySlug(String slug) {
        logger.info("Fetching published article by slug: {}", slug);
        
        Article article = articleRepository.findBySlugAndIsPublishedTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Published Article", "slug", slug));
        
        return mapToArticleDetailDTO(article);
    }

    

    
    @Override
    @Transactional(readOnly = true)
    public Page<ArticleSummaryDTO> getAdminArticles(String keyword, Boolean isPublished, Pageable pageable) {
        logger.info("ADMIN: Fetching articles with filters - Keyword: '{}', IsPublished: {}, Pageable: {}", keyword, isPublished, pageable);
        
        Specification<Article> spec = ArticleSpecifications.filterAdminArticles(keyword, isPublished);
        
        Page<Article> articlePage = articleRepository.findAll(spec, pageable);
        logger.debug("ADMIN: Found {} articles matching criteria.", articlePage.getTotalElements());
        
        return articlePage.map(this::mapToArticleSummaryDTO);
    }

    
    @Override
    @Transactional(readOnly = true)
    public ArticleDetailDTO getArticleByIdAdmin(Long id) {
        logger.info("ADMIN: Fetching article details for ID: {}", id);
        
        Article article = findArticleByIdOrThrow(id);
        
        return mapToArticleDetailDTO(article);
    }

    
    @Override
    @Transactional
    public ArticleDetailDTO createArticle(ArticleCreateUpdateDTO dto, String authorUsername) {
        logger.info("ADMIN: User '{}' creating article with title: {}", authorUsername, dto.getTitle());
        
        User author = userRepository.findByUsername(authorUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", authorUsername));

        
        String slug = generateUniqueSlug(dto.getTitle());
        
        if (articleRepository.existsBySlug(slug)) {
            throw new DataIntegrityViolationException("Slug '" + slug + "' đã tồn tại. Vui lòng chọn tiêu đề khác.");
        }


        
        Article newArticle = new Article();
        BeanUtils.copyProperties(dto, newArticle); 
        newArticle.setUser(author);
        newArticle.setSlug(slug);
        newArticle.setIsPublished(false); 
        newArticle.setPublishedAt(null);

        
        Article savedArticle = articleRepository.save(newArticle);
        logger.info("ADMIN: Article created successfully with ID: {}", savedArticle.getId());
        
        return mapToArticleDetailDTO(savedArticle);
    }

    
    @Override
    @Transactional
    public ArticleDetailDTO updateArticle(Long id, ArticleCreateUpdateDTO dto) {
        logger.info("ADMIN: Updating article with ID: {}", id);
        
        Article article = findArticleByIdOrThrow(id);

        
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setExcerpt(dto.getExcerpt());
        article.setFeaturedImageUrl(dto.getFeaturedImageUrl());

        
        if (!article.getTitle().equalsIgnoreCase(dto.getTitle())) {
            String newSlug = generateUniqueSlug(dto.getTitle(), id);
            
            if (!newSlug.equals(article.getSlug())) {
                if (articleRepository.existsBySlugAndIdNot(newSlug, id)) {
                    throw new DataIntegrityViolationException("Slug '" + newSlug + "' đã tồn tại. Vui lòng chọn tiêu đề khác.");
                }
                article.setSlug(newSlug);
                logger.debug("ADMIN: Regenerated slug for article ID {}: {}", id, newSlug);
            }
        }

        
        Article updatedArticle = articleRepository.save(article);
        logger.info("ADMIN: Article ID {} updated successfully.", id);
        
        return mapToArticleDetailDTO(updatedArticle);
    }

    
    @Override
    @Transactional
    public void deleteArticle(Long id) {
        logger.warn("ADMIN: Deleting article with ID: {}", id);
        
        if (!articleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Article", "id", id);
        }
        articleRepository.deleteById(id); 
        logger.info("ADMIN: Article ID {} deleted successfully.", id);
    }

    
    @Override
    @Transactional
    public ArticleDetailDTO publishArticle(Long id) {
        logger.info("ADMIN: Publishing article with ID: {}", id);
        Article article = findArticleByIdOrThrow(id);
        
        if (Boolean.TRUE.equals(article.getIsPublished())) { 
            logger.warn("ADMIN: Article ID {} is already published.", id);
            throw new BadRequestException("Bài viết đã được xuất bản rồi.");
        }
        
        article.setIsPublished(true);
        article.setPublishedAt(LocalDateTime.now());
        Article publishedArticle = articleRepository.save(article);
        logger.info("ADMIN: Article ID {} published successfully at {}", id, publishedArticle.getPublishedAt());
        
        return mapToArticleDetailDTO(publishedArticle);
    }

    
    @Override
    @Transactional
    public ArticleDetailDTO unpublishArticle(Long id) {
        logger.info("ADMIN: Unpublishing article with ID: {}", id);
        Article article = findArticleByIdOrThrow(id);
        
        if (Boolean.FALSE.equals(article.getIsPublished())) { 
            logger.warn("ADMIN: Article ID {} is already unpublished (draft).", id);
            throw new BadRequestException("Bài viết đang ở trạng thái nháp.");
        }
        
        article.setIsPublished(false);
        article.setPublishedAt(null);
        Article unpublishedArticle = articleRepository.save(article);
        logger.info("ADMIN: Article ID {} unpublished successfully.", id);
        
        return mapToArticleDetailDTO(unpublishedArticle);
    }

    

    
    private Article findArticleByIdOrThrow(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Article", "id", id));
    }

    
    private ArticleSummaryDTO mapToArticleSummaryDTO(Article article) {
        if (article == null) return null;
        ArticleSummaryDTO dto = new ArticleSummaryDTO();
        dto.setId(article.getId());
        dto.setTitle(article.getTitle());
        dto.setSlug(article.getSlug());
        dto.setExcerpt(article.getExcerpt());
        dto.setFeaturedImageUrl(article.getFeaturedImageUrl());
        if (article.getUser() != null) {
            dto.setAuthorUsername(article.getUser().getUsername());
        }
        dto.setPublishedAt(article.getPublishedAt()); 
        dto.setCreatedAt(article.getCreatedAt());
        
        dto.setIsPublished(article.getIsPublished()); 
        return dto;
    }

    
    private ArticleDetailDTO mapToArticleDetailDTO(Article article) {
        if (article == null) return null;
        ArticleDetailDTO dto = new ArticleDetailDTO();
        BeanUtils.copyProperties(article, dto, "user"); 
        if (article.getUser() != null) {
            dto.setAuthorUsername(article.getUser().getUsername());
            dto.setAuthorFullName(article.getUser().getFullName());
        }
        
        dto.setIsPublished(article.getIsPublished()); 
        return dto;
    }

    
    private String generateUniqueSlug(String title) {
        return generateUniqueSlug(title, null); 
    }

    
    private String generateUniqueSlug(String title, Long currentArticleId) {
        String baseSlug = slugify.slugify(title);
        
        if (baseSlug.isEmpty()) {
            baseSlug = "bai-viet-" + System.currentTimeMillis(); 
            logger.warn("Generated empty base slug for title '{}', using fallback '{}'", title, baseSlug);
        }
        String finalSlug = baseSlug;
        int counter = 1;
        while (true) {
            
            Optional<Article> existing = articleRepository.findBySlug(finalSlug);
            
            if (existing.isEmpty() || (currentArticleId != null && existing.get().getId().equals(currentArticleId))) {
                break;
            }
            
            finalSlug = baseSlug + "-" + counter++;
            
            if (counter > 100) {
                logger.error("Could not generate unique slug for title '{}' after 100 attempts. Base slug: '{}'", title, baseSlug);
                throw new IllegalStateException("Không thể tạo slug duy nhất cho bài viết.");
            }
        }
        logger.trace("Generated final slug '{}' for title '{}'", finalSlug, title);
        return finalSlug;
    }
}