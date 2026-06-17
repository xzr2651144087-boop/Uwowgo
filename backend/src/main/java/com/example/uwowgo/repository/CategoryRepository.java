package com.example.uwowgo.repository;

import com.example.uwowgo.entity.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderBySortOrderAscIdAsc();

    boolean existsByParentId(Long parentId);
}
