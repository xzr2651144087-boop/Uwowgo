package com.example.uwowgo.service;

import com.example.uwowgo.dto.BrandDto;
import com.example.uwowgo.entity.Brand;
import java.util.List;

public interface BrandService {
    List<Brand> list();

    Brand create(BrandDto.SaveRequest request);

    Brand update(Long id, BrandDto.SaveRequest request);

    void delete(Long id);
}
