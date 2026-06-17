package com.example.uwowgo.vo;

import java.util.List;

public final class CategoryVo {
    private CategoryVo() {
    }

    public record CategoryTree(
        Long id,
        Long parentId,
        String categoryName,
        Integer sortOrder,
        Integer status,
        List<CategoryTree> children
    ) {
    }
}
