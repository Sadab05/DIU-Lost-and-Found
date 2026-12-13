package com.diu.lostandfound.service;

import com.diu.lostandfound.model.HelpdeskRequest;
import com.diu.lostandfound.model.ItemPost;
import com.diu.lostandfound.model.PostStatus;
import com.diu.lostandfound.model.PostType;
import com.diu.lostandfound.model.RequestStatus;
import com.diu.lostandfound.model.RequestType;
import com.diu.lostandfound.repository.HelpdeskRequestRepository;
import com.diu.lostandfound.repository.ItemPostRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer managing the DIU Lost & Found Helpdesk verification workflow:
 * 1. Student submits a CLAIM (for a FOUND item) or FOUND_REPORT (for a LOST item).
 * 2. Linked ItemPost transitions to PENDING_APPROVAL.
 * 3. Admin physically verifies at the Helpdesk and either Approves (-> RESOLVED)
 *    or Rejects (reverts post to OPEN if no other pending requests remain).
 */
@Service
public class HelpdeskRequestService {

    private final HelpdeskRequestRepository helpdeskRequestRepository;
    private final ItemPostRepository itemPostRepository;

    /**
     * Constructor Injection for loose coupling and clean OOP design.
     */
    public HelpdeskRequestService(HelpdeskRequestRepository helpdeskRequestRepository,
                                  ItemPostRepository itemPostRepository) {
        this.helpdeskRequestRepository = helpdeskRequestRepository;
        this.itemPostRepository = itemPostRepository;
    }

    public List<HelpdeskRequest> getPendingRequests() {
        return helpdeskRequestRepository.findByStatusOrderByCreatedAtDesc(RequestStatus.PENDING);
    }

    public List<HelpdeskRequest> getProcessedRequests() {
        return helpdeskRequestRepository.findByStatusNotOrderByCreatedAtDesc(RequestStatus.PENDING);
    }

    public long countPendingRequests() {
        return helpdeskRequestRepository.countByStatus(RequestStatus.PENDING);
    }

    /**
     * Submits a new HelpdeskRequest for a given ItemPost and marks the post as PENDING_APPROVAL.
     */
    @Transactional
    public HelpdeskRequest submitRequest(Long postId, HelpdeskRequest request) {
        ItemPost post = itemPostRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Item post not found with ID: " + postId));

        if (post.getStatus() == PostStatus.RESOLVED) {
            throw new IllegalStateException("This item post has already been resolved.");
        }

        // Automatically choose request type based on whether the item was LOST or FOUND
        RequestType derivedType = (post.getPostType() == PostType.FOUND)
                ? RequestType.CLAIM
                : RequestType.FOUND_REPORT;

        // Ensure JPA treats this as a brand-new record (never overwrites an existing ID)
        request.setId(null);
        request.setItemPost(post);
        request.setRequestType(derivedType);
        request.setStatus(RequestStatus.PENDING);

        post.setStatus(PostStatus.PENDING_APPROVAL);
        itemPostRepository.save(post);

        return helpdeskRequestRepository.save(request);
    }

    /**
     * Admin approves a pending request after verifying student ID / physical handover.
     * Marks the request APPROVED and the linked ItemPost RESOLVED.
     */
    @Transactional
    public void approveRequest(Long requestId, String adminRemarks) {
        HelpdeskRequest request = helpdeskRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Helpdesk request not found: " + requestId));

        request.setStatus(RequestStatus.APPROVED);
        if (adminRemarks != null && !adminRemarks.trim().isEmpty()) {
            request.setAdminRemarks(adminRemarks.trim());
        } else {
            request.setAdminRemarks("Verified and confirmed at DIU Helpdesk.");
        }

        ItemPost post = request.getItemPost();
        post.setStatus(PostStatus.RESOLVED);

        itemPostRepository.save(post);
        helpdeskRequestRepository.save(request);
    }

    /**
     * Admin rejects an invalid or unverified request.
     * Reverts the linked ItemPost back to OPEN if no other PENDING requests remain for it.
     */
    @Transactional
    public void rejectRequest(Long requestId, String adminRemarks) {
        HelpdeskRequest request = helpdeskRequestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Helpdesk request not found: " + requestId));

        request.setStatus(RequestStatus.REJECTED);
        if (adminRemarks != null && !adminRemarks.trim().isEmpty()) {
            request.setAdminRemarks(adminRemarks.trim());
        } else {
            request.setAdminRemarks("Verification did not match item records.");
        }
        helpdeskRequestRepository.save(request);

        ItemPost post = request.getItemPost();
        long remainingPending = helpdeskRequestRepository
                .countByItemPostIdAndStatus(post.getId(), RequestStatus.PENDING);

        if (remainingPending == 0 && post.getStatus() != PostStatus.RESOLVED) {
            post.setStatus(PostStatus.OPEN);
            itemPostRepository.save(post);
        }
    }
}
