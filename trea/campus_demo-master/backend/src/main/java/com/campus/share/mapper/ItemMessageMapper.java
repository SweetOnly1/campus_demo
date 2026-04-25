package com.campus.share.mapper;

import com.campus.share.entity.ItemMessage;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ItemMessageMapper {

    ItemMessage findById(@Param("messageId") Long messageId);

    List<ItemMessage> findByItemItemIdOrderByCreatedAtAsc(@Param("itemId") Long itemId);

    List<ItemMessage> searchForAdmin(@Param("keyword") String keyword,
                                     @Param("itemId") Long itemId,
                                     @Param("senderUserId") Long senderUserId,
                                     @Param("createdAfter") LocalDateTime createdAfter,
                                     @Param("createdBefore") LocalDateTime createdBefore,
                                     @Param("offset") int offset,
                                     @Param("limit") int limit);

    long searchForAdminCount(@Param("keyword") String keyword,
                             @Param("itemId") Long itemId,
                             @Param("senderUserId") Long senderUserId,
                             @Param("createdAfter") LocalDateTime createdAfter,
                             @Param("createdBefore") LocalDateTime createdBefore);

    boolean existsByItemItemId(@Param("itemId") Long itemId);

    void deleteByItemItemId(@Param("itemId") Long itemId);

    boolean existsBySenderUserId(@Param("senderUserId") Long senderUserId);

    void deleteBySenderUserId(@Param("senderUserId") Long senderUserId);

    void insert(ItemMessage message);

    void deleteById(@Param("messageId") Long messageId);
}
