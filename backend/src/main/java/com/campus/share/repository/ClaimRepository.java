package com.campus.share.repository;

import com.campus.share.entity.Claim;
import com.campus.share.entity.ClaimStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByRequesterUserIdOrderByCreatedAtDesc(Long requesterId);

    List<Claim> findByItemDonorUserIdOrderByCreatedAtDesc(Long ownerId);

    boolean existsByItemItemIdAndRequesterUserIdAndClaimStatus(Long itemId, Long requesterId, ClaimStatus claimStatus);

    List<Claim> findByItemItemIdAndClaimStatus(Long itemId, ClaimStatus claimStatus);

    boolean existsByItemItemId(Long itemId);

    List<Claim> findByItemItemIdOrderByCreatedAtDesc(Long itemId);

    boolean existsByRequesterUserId(Long requesterUserId);

    boolean existsByItemDonorUserId(Long donorUserId);

    void deleteByItemItemId(Long itemId);

    void deleteByRequesterUserId(Long requesterUserId);
}
