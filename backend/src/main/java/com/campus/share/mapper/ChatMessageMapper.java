package com.campus.share.mapper;

import com.campus.share.entity.ChatMessage;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ChatMessageMapper {

    List<ChatMessage> findHistory(@Param("currentUserId") Long currentUserId,
                                  @Param("peerUserId") Long peerUserId,
                                  @Param("itemId") Long itemId);

    List<ChatMessage> findRecentForUser(@Param("currentUserId") Long currentUserId,
                                        @Param("limit") int limit);

    boolean existsByItemItemId(@Param("itemId") Long itemId);

    void deleteByItemItemId(@Param("itemId") Long itemId);

    boolean existsBySenderUserIdOrRecipientUserId(@Param("senderUserId") Long senderUserId,
                                                   @Param("recipientUserId") Long recipientUserId);

    void deleteBySenderUserIdOrRecipientUserId(@Param("senderUserId") Long senderUserId,
                                               @Param("recipientUserId") Long recipientUserId);

    void insert(ChatMessage message);
}
