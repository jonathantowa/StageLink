package com.stagelink.api.performance.repository;

import com.stagelink.api.performance.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByStatusOrderBySortOrderAscCategoryIdAsc(String status);
}