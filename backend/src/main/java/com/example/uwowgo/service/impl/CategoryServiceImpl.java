package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.dto.CategoryDto;
import com.example.uwowgo.entity.Category;
import com.example.uwowgo.repository.CategoryRepository;
import com.example.uwowgo.service.CategoryService;
import com.example.uwowgo.vo.CategoryVo;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    public List<CategoryVo.CategoryTree> listTree() {
        List<Category> categories = categoryRepository.findAllByOrderBySortOrderAscIdAsc();
        Map<Long, List<Category>> children = categories.stream()
            .filter(category -> category.getParentId() != null)
            .collect(Collectors.groupingBy(Category::getParentId));

        return categories.stream()
            .filter(category -> category.getParentId() == null)
            .sorted(Comparator.comparing(Category::getSortOrder).thenComparing(Category::getId))
            .map(category -> buildTree(category, children))
            .toList();
    }

    @Override
    public List<Category> listFlat() {
        return categoryRepository.findAllByOrderBySortOrderAscIdAsc();
    }

    @Override
    @Transactional
    public Category create(CategoryDto.SaveRequest request) {
        validateParent(request.parentId(), null);
        return categoryRepository.save(Category.builder()
            .parentId(request.parentId())
            .categoryName(request.categoryName())
            .sortOrder(request.sortOrder())
            .status(request.status())
            .build());
    }

    @Override
    @Transactional
    public Category update(Long id, CategoryDto.SaveRequest request) {
        Category category = getEntity(id);
        validateParent(request.parentId(), id);
        category.setParentId(request.parentId());
        category.setCategoryName(request.categoryName());
        category.setSortOrder(request.sortOrder());
        category.setStatus(request.status());
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (categoryRepository.existsByParentId(id)) {
            throw new BusinessException("请先删除子分类");
        }
        try {
            categoryRepository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("当前分类已被商品使用，无法删除");
        }
    }

    private Category getEntity(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new BusinessException("分类不存在"));
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null) {
            return;
        }
        if (currentId != null && currentId.equals(parentId)) {
            throw new BusinessException("父分类不能是自己");
        }
        if (!categoryRepository.existsById(parentId)) {
            throw new BusinessException("父分类不存在");
        }
    }

    private CategoryVo.CategoryTree buildTree(Category category, Map<Long, List<Category>> childrenMap) {
        List<CategoryVo.CategoryTree> children = childrenMap.getOrDefault(category.getId(), List.of())
            .stream()
            .sorted(Comparator.comparing(Category::getSortOrder).thenComparing(Category::getId))
            .map(child -> buildTree(child, childrenMap))
            .toList();

        return new CategoryVo.CategoryTree(
            category.getId(),
            category.getParentId(),
            category.getCategoryName(),
            category.getSortOrder(),
            category.getStatus(),
            children
        );
    }
}
