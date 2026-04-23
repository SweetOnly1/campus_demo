package com.campus.share.repository;

import com.campus.share.entity.ItemCategory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemCategoryRepository extends JpaRepository<ItemCategory, Long> {

    boolean existsByCategoryName(String categoryName);

    Optional<ItemCategory> findByCategoryName(String categoryName);
}
