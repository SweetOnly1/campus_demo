package com.campus.share.mapper;

import com.campus.share.entity.ItemCategory;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ItemCategoryMapper {

    ItemCategory findById(@Param("categoryId") Long categoryId);

    List<ItemCategory> findAll();

    boolean existsByCategoryName(@Param("categoryName") String categoryName);

    ItemCategory findByCategoryName(@Param("categoryName") String categoryName);

    void insert(ItemCategory category);

    void update(ItemCategory category);

    void deleteById(@Param("categoryId") Long categoryId);
}
