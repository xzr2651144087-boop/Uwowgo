package com.example.uwowgo.service;

import com.example.uwowgo.dto.CategoryDto;
import com.example.uwowgo.entity.Category;
import com.example.uwowgo.vo.CategoryVo;
import java.util.List;

public interface CategoryService {
    List<CategoryVo.CategoryTree> listTree();

    List<Category> listFlat();

    Category create(CategoryDto.SaveRequest request);

    Category update(Long id, CategoryDto.SaveRequest request);

    void delete(Long id);
}
