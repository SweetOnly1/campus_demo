package com.campus.share.mapper;

import com.campus.share.entity.Item;
import com.campus.share.entity.ItemApprovalStatus;
import com.campus.share.entity.ItemStatus;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ItemMapper {

    Item findById(@Param("itemId") Long itemId);

    List<Item> findByDonorUserIdOrderByCreatedAtDesc(@Param("donorId") Long donorId);

    Item findByItemIdAndDonorUserId(@Param("itemId") Long itemId, @Param("donorId") Long donorId);

    List<Item> findAvailableByFilters(@Param("status") ItemStatus status,
                                      @Param("approvalStatus") ItemApprovalStatus approvalStatus,
                                      @Param("keyword") String keyword,
                                      @Param("category") String category,
                                      @Param("createdAfter") LocalDateTime createdAfter,
                                      @Param("createdBefore") LocalDateTime createdBefore,
                                      @Param("sortBy") String sortBy,
                                      @Param("sortDirection") String sortDirection,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    long findAvailableByFiltersCount(@Param("status") ItemStatus status,
                                     @Param("approvalStatus") ItemApprovalStatus approvalStatus,
                                     @Param("keyword") String keyword,
                                     @Param("category") String category,
                                     @Param("createdAfter") LocalDateTime createdAfter,
                                     @Param("createdBefore") LocalDateTime createdBefore);

    List<Item> searchForAdmin(@Param("keyword") String keyword,
                              @Param("category") String category,
                              @Param("itemStatus") ItemStatus itemStatus,
                              @Param("approvalStatus") ItemApprovalStatus approvalStatus,
                              @Param("createdAfter") LocalDateTime createdAfter,
                              @Param("createdBefore") LocalDateTime createdBefore,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    long searchForAdminCount(@Param("keyword") String keyword,
                             @Param("category") String category,
                             @Param("itemStatus") ItemStatus itemStatus,
                             @Param("approvalStatus") ItemApprovalStatus approvalStatus,
                             @Param("createdAfter") LocalDateTime createdAfter,
                             @Param("createdBefore") LocalDateTime createdBefore);

    boolean existsByDonorUserId(@Param("donorUserId") Long donorUserId);

    long countByCategory(@Param("category") String category);

    int bulkRenameCategory(@Param("oldCategory") String oldCategory, @Param("newCategory") String newCategory);

    int bulkApprovePendingItems();

    List<Item> findAllById(@Param("itemIds") List<Long> itemIds);

    List<String> findDistinctCategories();

    List<String> findDistinctItemNames(@Param("keyword") String keyword);

    void insert(Item item);

    void update(Item item);

    void deleteById(@Param("itemId") Long itemId);
}
