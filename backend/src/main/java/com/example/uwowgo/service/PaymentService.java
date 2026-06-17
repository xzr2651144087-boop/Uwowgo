package com.example.uwowgo.service;

import com.example.uwowgo.dto.PaymentDto;
import java.util.Map;

public interface PaymentService {
    Map<String, Object> pay(PaymentDto.PayRequest request);
}
