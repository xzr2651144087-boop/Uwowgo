package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.dto.BrandDto;
import com.example.uwowgo.entity.Brand;
import com.example.uwowgo.repository.BrandRepository;
import com.example.uwowgo.service.BrandService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {
    private final BrandRepository brandRepository;

    @Override
    public List<Brand> list() {
        return brandRepository.findAllByOrderByIdDesc();
    }

    @Override
    @Transactional
    public Brand create(BrandDto.SaveRequest request) {
        if (brandRepository.existsByBrandName(request.brandName())) {
            throw new BusinessException("品牌名称已存在");
        }
        return brandRepository.save(Brand.builder()
            .brandName(request.brandName())
            .logoUrl(request.logoUrl())
            .description(request.description())
            .status(request.status())
            .build());
    }

    @Override
    @Transactional
    public Brand update(Long id, BrandDto.SaveRequest request) {
        Brand brand = getEntity(id);
        if (brandRepository.existsByBrandNameAndIdNot(request.brandName(), id)) {
            throw new BusinessException("品牌名称已存在");
        }
        brand.setBrandName(request.brandName());
        brand.setLogoUrl(request.logoUrl());
        brand.setDescription(request.description());
        brand.setStatus(request.status());
        return brandRepository.save(brand);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getEntity(id);
        try {
            brandRepository.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("当前品牌已被商品使用，无法删除");
        }
    }

    private Brand getEntity(Long id) {
        return brandRepository.findById(id).orElseThrow(() -> new BusinessException("品牌不存在"));
    }
}
