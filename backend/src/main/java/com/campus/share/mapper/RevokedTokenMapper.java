package com.campus.share.mapper;

import com.campus.share.entity.RevokedToken;
import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RevokedTokenMapper {

    boolean existsByTokenJti(@Param("tokenJti") String tokenJti);

    boolean existsByUserId(@Param("userId") Long userId);

    void deleteByUserId(@Param("userId") Long userId);

    void deleteByTokenExpiresAtBefore(@Param("time") LocalDateTime time);

    void insert(RevokedToken revokedToken);
}
