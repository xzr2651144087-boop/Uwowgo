package com.example.uwowgo.service;

import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.AfterSaleDto;
import com.example.uwowgo.entity.AfterSale;
import java.util.List;
import java.util.Map;

public interface AfterSaleService {
    AfterSale create(AfterSaleDto.SaveRequest request);

    List<Map<String, Object>> getUserAfterSales(Long userId);

    PageResult<Map<String, Object>> getAdminAfterSales(String status, int page, int size);

    AfterSale handle(Long id, String status);
}
