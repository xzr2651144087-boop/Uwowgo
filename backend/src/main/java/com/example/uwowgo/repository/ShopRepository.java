package com.example.uwowgo.repository;

import com.example.uwowgo.entity.Shop;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopRepository extends JpaRepository<Shop, Long> {
    List<Shop> findByStatusOrderByIdAsc(Integer status);
}
