package com.example.uwowgo.repository;

import com.example.uwowgo.entity.Brand;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<Brand> findAllByOrderByIdDesc();

    boolean existsByBrandName(String brandName);

    boolean existsByBrandNameAndIdNot(String brandName, Long id);
}
