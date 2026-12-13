package com.diu.lostandfound.repository;

import com.diu.lostandfound.model.ItemPost;
import com.diu.lostandfound.model.PostStatus;
import com.diu.lostandfound.model.PostType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * OOP Principle: ABSTRACTION & POLYMORPHISM.
 *
 * By extending JpaRepository, we declare what database operations we need
 * without writing boilerplate SQL or JDBC code. Spring Data JPA generates
 * the concrete implementation automatically at runtime.
 */
@Repository
public interface ItemPostRepository extends JpaRepository<ItemPost, Long> {

    List<ItemPost> findAllByOrderByCreatedAtDesc();

    List<ItemPost> findByPostTypeOrderByCreatedAtDesc(PostType postType);

    long countByPostType(PostType postType);

    long countByStatus(PostStatus status);

    /**
     * Flexible search query supporting optional postType, category, and keyword
     * across title, description, and campus location.
     */
    @Query("SELECT p FROM ItemPost p WHERE "
            + "(:postType IS NULL OR p.postType = :postType) AND "
            + "(:category = '' OR p.category = :category) AND "
            + "(:keyword = '' OR "
            + "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(p.location) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
            + "ORDER BY p.createdAt DESC")
    List<ItemPost> searchPosts(@Param("postType") PostType postType,
                               @Param("category") String category,
                               @Param("keyword") String keyword);
}
