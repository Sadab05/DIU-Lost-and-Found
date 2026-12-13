package com.diu.lostandfound.controller;

import com.diu.lostandfound.model.HelpdeskRequest;
import com.diu.lostandfound.model.ItemPost;
import com.diu.lostandfound.model.PostStatus;
import com.diu.lostandfound.model.PostType;
import com.diu.lostandfound.model.RequestType;
import com.diu.lostandfound.service.HelpdeskRequestService;
import com.diu.lostandfound.service.ItemPostService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC Controller serving all public student pages (no login required):
 * - Dashboard / All Posts (/)
 * - Lost Items (/lost)
 * - Found Items (/found)
 * - Post a Query Form (/post/new)
 * - Claim / Found Report Action Form (/posts/{id}/request)
 */
@Controller
public class PublicPortalController {

    private final ItemPostService itemPostService;
    private final HelpdeskRequestService helpdeskRequestService;

    /**
     * Constructor Injection: receives service beans managed by Spring.
     */
    public PublicPortalController(ItemPostService itemPostService,
                                  HelpdeskRequestService helpdeskRequestService) {
        this.itemPostService = itemPostService;
        this.helpdeskRequestService = helpdeskRequestService;
    }

    /**
     * Public Dashboard showing hero banner, live stats, quick-action tiles,
     * search/filter bar, and all Lost & Found posts.
     */
    @GetMapping("/")
    public String showDashboard(@RequestParam(value = "keyword", required = false) String keyword,
                                @RequestParam(value = "category", required = false) String category,
                                Model model) {
        List<ItemPost> posts = itemPostService.searchPosts(null, category, keyword);

        model.addAttribute("posts", posts);
        model.addAttribute("totalPosts", itemPostService.countTotalPosts());
        model.addAttribute("lostCount", itemPostService.countByType(PostType.LOST));
        model.addAttribute("foundCount", itemPostService.countByType(PostType.FOUND));
        model.addAttribute("resolvedCount", itemPostService.countByStatus(PostStatus.RESOLVED));
        model.addAttribute("categories", ItemPostService.CATEGORIES);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategory", category != null ? category : "");
        model.addAttribute("activePage", "dashboard");

        return "index";
    }

    /**
     * Displays only LOST item posts.
     */
    @GetMapping("/lost")
    public String showLostItems(@RequestParam(value = "keyword", required = false) String keyword,
                                @RequestParam(value = "category", required = false) String category,
                                Model model) {
        List<ItemPost> lostPosts = itemPostService.searchPosts(PostType.LOST, category, keyword);

        model.addAttribute("posts", lostPosts);
        model.addAttribute("totalCount", itemPostService.countByType(PostType.LOST));
        model.addAttribute("categories", ItemPostService.CATEGORIES);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategory", category != null ? category : "");
        model.addAttribute("activePage", "lost");

        return "lost";
    }

    /**
     * Displays only FOUND item posts.
     */
    @GetMapping("/found")
    public String showFoundItems(@RequestParam(value = "keyword", required = false) String keyword,
                                 @RequestParam(value = "category", required = false) String category,
                                 Model model) {
        List<ItemPost> foundPosts = itemPostService.searchPosts(PostType.FOUND, category, keyword);

        model.addAttribute("posts", foundPosts);
        model.addAttribute("totalCount", itemPostService.countByType(PostType.FOUND));
        model.addAttribute("categories", ItemPostService.CATEGORIES);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedCategory", category != null ? category : "");
        model.addAttribute("activePage", "found");

        return "found";
    }

    /**
     * Displays the form to report a new Lost or Found item.
     */
    @GetMapping("/post/new")
    public String showCreatePostForm(@RequestParam(value = "type", required = false) PostType type,
                                     Model model) {
        ItemPost itemPost = new ItemPost();
        itemPost.setPostType(type != null ? type : PostType.LOST);
        itemPost.setEventDate(LocalDate.now());

        model.addAttribute("itemPost", itemPost);
        model.addAttribute("categories", ItemPostService.CATEGORIES);
        model.addAttribute("locations", ItemPostService.CAMPUS_LOCATIONS);
        model.addAttribute("activePage", "new-post");

        return "post-form";
    }

    /**
     * Validates and saves a newly submitted Lost/Found item post.
     */
    @PostMapping("/post/new")
    public String handleCreatePost(@Valid @ModelAttribute("itemPost") ItemPost itemPost,
                                   BindingResult bindingResult,
                                   @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", ItemPostService.CATEGORIES);
            model.addAttribute("locations", ItemPostService.CAMPUS_LOCATIONS);
            model.addAttribute("activePage", "new-post");
            return "post-form";
        }

        ItemPost savedPost = itemPostService.createPost(itemPost, imageFile);

        if (savedPost.getPostType() == PostType.FOUND) {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Found item \"" + savedPost.getTitle() + "\" posted successfully! "
                            + "Reminder: Please drop the found item at the DIU Lost & Found Helpdesk for safekeeping.");
        } else {
            redirectAttributes.addFlashAttribute("successMessage",
                    "Lost item \"" + savedPost.getTitle() + "\" posted successfully! "
                            + "Check back regularly or wait for Helpdesk notification.");
        }

        return "redirect:/";
    }

    /**
     * Displays the Claim Item (for FOUND posts) or I Found This (for LOST posts) form.
     */
    @GetMapping("/posts/{postId}/request")
    public String showHelpdeskRequestForm(@PathVariable("postId") Long postId,
                                          Model model,
                                          RedirectAttributes redirectAttributes) {
        Optional<ItemPost> postOpt = itemPostService.getPostById(postId);
        if (postOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "The requested item post could not be found.");
            return "redirect:/";
        }

        ItemPost post = postOpt.get();
        if (post.getStatus() == PostStatus.RESOLVED) {
            redirectAttributes.addFlashAttribute("errorMessage", "This item post has already been resolved.");
            return "redirect:/";
        }

        HelpdeskRequest request = new HelpdeskRequest();
        request.setRequestType(post.getPostType() == PostType.FOUND ? RequestType.CLAIM : RequestType.FOUND_REPORT);

        model.addAttribute("itemPost", post);
        model.addAttribute("helpdeskRequest", request);
        model.addAttribute("activePage", post.getPostType() == PostType.FOUND ? "found" : "lost");

        return "request-form";
    }

    /**
     * Validates and submits a HelpdeskRequest, marks the linked post PENDING_APPROVAL,
     * and displays a confirmation banner with a Helpdesk Reference ID.
     */
    @PostMapping("/posts/{postId}/request")
    public String handleHelpdeskRequest(@PathVariable("postId") Long postId,
                                        @Valid @ModelAttribute("helpdeskRequest") HelpdeskRequest helpdeskRequest,
                                        BindingResult bindingResult,
                                        Model model,
                                        RedirectAttributes redirectAttributes) {
        Optional<ItemPost> postOpt = itemPostService.getPostById(postId);
        if (postOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "The requested item post could not be found.");
            return "redirect:/";
        }

        ItemPost post = postOpt.get();
        if (bindingResult.hasErrors()) {
            helpdeskRequest.setRequestType(
                    post.getPostType() == PostType.FOUND ? RequestType.CLAIM : RequestType.FOUND_REPORT
            );
            model.addAttribute("itemPost", post);
            model.addAttribute("activePage", post.getPostType() == PostType.FOUND ? "found" : "lost");
            return "request-form";
        }

        HelpdeskRequest savedRequest = helpdeskRequestService.submitRequest(postId, helpdeskRequest);

        String instruction = (savedRequest.getRequestType() == RequestType.CLAIM)
                ? "Please visit the DIU Lost & Found Helpdesk with your Student ID to verify and collect the item."
                : "Please drop the item off at the DIU Lost & Found Helpdesk so an Admin can confirm physical handover.";

        redirectAttributes.addFlashAttribute("referenceCode", savedRequest.getReferenceCode());
        redirectAttributes.addFlashAttribute("successMessage",
                "Request submitted for \"" + post.getTitle() + "\"! " + instruction);

        return "redirect:/";
    }
}
