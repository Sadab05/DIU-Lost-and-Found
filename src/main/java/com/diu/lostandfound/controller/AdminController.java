package com.diu.lostandfound.controller;

import com.diu.lostandfound.model.PostStatus;
import com.diu.lostandfound.service.HelpdeskRequestService;
import com.diu.lostandfound.service.ItemPostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC Controller for the secure Admin Helpdesk area (/admin/**).
 * All routes except /admin/login require ROLE_ADMIN via SecurityConfig.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ItemPostService itemPostService;
    private final HelpdeskRequestService helpdeskRequestService;

    public AdminController(ItemPostService itemPostService,
                           HelpdeskRequestService helpdeskRequestService) {
        this.itemPostService = itemPostService;
        this.helpdeskRequestService = helpdeskRequestService;
    }

    /**
     * Custom DIU-themed Admin Login page.
     */
    @GetMapping("/login")
    public String showAdminLogin() {
        return "admin-login";
    }

    /**
     * Admin Helpdesk Dashboard displaying summary stats, pending verification requests,
     * processed request history, and all item posts for moderation.
     */
    @GetMapping("/dashboard")
    public String showAdminDashboard(Model model) {
        model.addAttribute("pendingRequestsCount", helpdeskRequestService.countPendingRequests());
        model.addAttribute("openPostsCount", itemPostService.countByStatus(PostStatus.OPEN));
        model.addAttribute("resolvedPostsCount", itemPostService.countByStatus(PostStatus.RESOLVED));
        model.addAttribute("totalPostsCount", itemPostService.countTotalPosts());

        model.addAttribute("pendingRequests", helpdeskRequestService.getPendingRequests());
        model.addAttribute("processedRequests", helpdeskRequestService.getProcessedRequests());
        model.addAttribute("allPosts", itemPostService.getAllPosts());
        model.addAttribute("activePage", "admin");

        return "admin-dashboard";
    }

    /**
     * Approves a pending HelpdeskRequest and marks its linked ItemPost as RESOLVED.
     */
    @PostMapping("/requests/{id}/approve")
    public String approveRequest(@PathVariable("id") Long id,
                                 @RequestParam(value = "adminRemarks", required = false) String adminRemarks,
                                 RedirectAttributes redirectAttributes) {
        helpdeskRequestService.approveRequest(id, adminRemarks);
        redirectAttributes.addFlashAttribute("successMessage",
                "Helpdesk request DIU-HD-" + String.format("%04d", id)
                        + " approved. Linked item post is now marked RESOLVED.");
        return "redirect:/admin/dashboard";
    }

    /**
     * Rejects a pending HelpdeskRequest and reverts its linked ItemPost back to OPEN
     * if no other pending requests remain.
     */
    @PostMapping("/requests/{id}/reject")
    public String rejectRequest(@PathVariable("id") Long id,
                                @RequestParam(value = "adminRemarks", required = false) String adminRemarks,
                                RedirectAttributes redirectAttributes) {
        helpdeskRequestService.rejectRequest(id, adminRemarks);
        redirectAttributes.addFlashAttribute("infoMessage",
                "Helpdesk request DIU-HD-" + String.format("%04d", id)
                        + " rejected. Item post status updated accordingly.");
        return "redirect:/admin/dashboard";
    }

    /**
     * Deletes an invalid or spam ItemPost along with any linked requests.
     */
    @PostMapping("/posts/{id}/delete")
    public String deletePost(@PathVariable("id") Long id,
                             RedirectAttributes redirectAttributes) {
        itemPostService.deletePost(id);
        redirectAttributes.addFlashAttribute("infoMessage",
                "Item post #" + id + " has been removed from the portal.");
        return "redirect:/admin/dashboard";
    }
}
