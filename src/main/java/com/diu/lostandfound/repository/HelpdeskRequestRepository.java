package com.diu.lostandfound.repository;

import com.diu.lostandfound.model.HelpdeskRequest;
import com.diu.lostandfound.model.RequestStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing HelpdeskRequest records in MySQL.
 */
@Repository
public interface HelpdeskRequestRepository extends JpaRepository<HelpdeskRequest, Long> {

    List<HelpdeskRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status);

    List<HelpdeskRequest> findByStatusNotOrderByCreatedAtDesc(RequestStatus status);

    List<HelpdeskRequest> findAllByOrderByCreatedAtDesc();

    long countByStatus(RequestStatus status);

    long countByItemPostIdAndStatus(Long postId, RequestStatus status);

    void deleteByItemPostId(Long postId);
}
