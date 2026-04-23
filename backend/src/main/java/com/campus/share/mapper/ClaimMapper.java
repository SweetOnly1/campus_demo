package com.campus.share.mapper;

import com.campus.share.entity.Claim;
import com.campus.share.entity.ClaimStatus;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ClaimMapper {

    Claim findById(@Param("claimId") Long claimId);

    List<Claim> findByRequesterUserIdOrderByCreatedAtDesc(@Param("requesterId") Long requesterId);

    List<Claim> findByItemDonorUserIdOrderByCreatedAtDesc(@Param("ownerId") Long ownerId);

    boolean existsByItemItemIdAndRequesterUserIdAndClaimStatus(@Param("itemId") Long itemId,
                                                               @Param("requesterId") Long requesterId,
                                                               @Param("claimStatus") ClaimStatus claimStatus);

    List<Claim> findByItemItemIdAndClaimStatus(@Param("itemId") Long itemId, @Param("claimStatus") ClaimStatus claimStatus);

    boolean existsByItemItemId(@Param("itemId") Long itemId);

    List<Claim> findByItemItemIdOrderByCreatedAtDesc(@Param("itemId") Long itemId);

    boolean existsByRequesterUserId(@Param("requesterUserId") Long requesterUserId);

    boolean existsByItemDonorUserId(@Param("donorUserId") Long donorUserId);

    void deleteByItemItemId(@Param("itemId") Long itemId);

    void deleteByRequesterUserId(@Param("requesterUserId") Long requesterUserId);

    void insert(Claim claim);

    void update(Claim claim);
}
