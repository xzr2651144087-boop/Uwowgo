package com.example.uwowgo.common;

import java.util.List;
import org.springframework.data.domain.Page;

public record PageResult<T>(List<T> records, long total, int page, int size) {

    public static <T> PageResult<T> of(Page<T> page) {
        return new PageResult<>(
            page.getContent(),
            page.getTotalElements(),
            page.getNumber() + 1,
            page.getSize()
        );
    }
}
