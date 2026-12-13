package com.diu.lostandfound.service;

import com.diu.lostandfound.model.ItemPost;
import com.diu.lostandfound.model.PostStatus;
import com.diu.lostandfound.model.PostType;
import com.diu.lostandfound.repository.HelpdeskRequestRepository;
import com.diu.lostandfound.repository.ItemPostRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service layer encapsulating all business logic for Lost & Found item posts.
 *
 * OOP Principle: DEPENDENCY INJECTION (Constructor Injection) & ABSTRACTION.
 * Controllers interact with this service instead of accessing repositories directly.
 */
@Service
public class ItemPostService {

    public static final List<String> CATEGORIES = List.of(
            "Electronics",
            "ID Card",
            "Books & Notes",
            "Accessories",
            "Keys",
            "Other"
    );

    public static final List<String> CAMPUS_LOCATIONS = List.of(
            "AB4 Building",
            "Knowledge Tower",
            "DSC Cafeteria",
            "DSC Central Library",
            "AB1 Building",
            "Inspiration Building",
            "Innovation Lab",
            "DSC Transport Hub",
            "Main Gate / Campus Field"
    );

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            ".png", ".jpg", ".jpeg", ".gif", ".webp"
    );

    private final ItemPostRepository itemPostRepository;
    private final HelpdeskRequestRepository helpdeskRequestRepository;
    private final String uploadDir;

    /**
     * Constructor Injection: Spring supplies the repository implementations
     * and the configured upload folder path automatically.
     */
    public ItemPostService(ItemPostRepository itemPostRepository,
                           HelpdeskRequestRepository helpdeskRequestRepository,
                           @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.itemPostRepository = itemPostRepository;
        this.helpdeskRequestRepository = helpdeskRequestRepository;
        this.uploadDir = uploadDir;
    }

    public List<ItemPost> getAllPosts() {
        return itemPostRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<ItemPost> getPostsByType(PostType postType) {
        return itemPostRepository.findByPostTypeOrderByCreatedAtDesc(postType);
    }

    public List<ItemPost> searchPosts(PostType postType, String category, String keyword) {
        String safeCategory = (category == null) ? "" : category.trim();
        String safeKeyword = (keyword == null) ? "" : keyword.trim();
        return itemPostRepository.searchPosts(postType, safeCategory, safeKeyword);
    }

    public Optional<ItemPost> getPostById(Long id) {
        return itemPostRepository.findById(id);
    }

    public long countTotalPosts() {
        return itemPostRepository.count();
    }

    public long countByType(PostType postType) {
        return itemPostRepository.countByPostType(postType);
    }

    public long countByStatus(PostStatus status) {
        return itemPostRepository.countByStatus(status);
    }

    /**
     * Creates and saves a new Lost or Found ItemPost, including an optional photo upload.
     */
    @Transactional
    public ItemPost createPost(ItemPost post, MultipartFile imageFile) {
        post.setId(null);
        post.setStatus(PostStatus.OPEN);

        if (imageFile != null && !imageFile.isEmpty()) {
            String savedImagePath = storeImage(imageFile);
            if (savedImagePath != null) {
                post.setImagePath(savedImagePath);
            }
        }

        return itemPostRepository.save(post);
    }

    /**
     * Deletes a post along with any linked HelpdeskRequest records so foreign
     * key constraints in MySQL are satisfied cleanly.
     */
    @Transactional
    public void deletePost(Long postId) {
        helpdeskRequestRepository.deleteByItemPostId(postId);
        itemPostRepository.deleteById(postId);
    }

    /**
     * Helper method that saves an optional uploaded image to the local uploads/ directory
     * using a unique UUID filename to avoid filename collisions.
     */
    private String storeImage(MultipartFile imageFile) {
        String originalFilename = imageFile.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            return null;
        }

        String extension = originalFilename
                .substring(originalFilename.lastIndexOf('.'))
                .toLowerCase();

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return null;
        }

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);

            String uniqueFileName = UUID.randomUUID() + extension;
            Path targetPath = uploadPath.resolve(uniqueFileName);
            Files.copy(imageFile.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            return "/uploads/" + uniqueFileName;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save uploaded image file.", ex);
        }
    }
}
