package com.example.uwowgo.service;

import com.example.uwowgo.dto.AddressDto;
import com.example.uwowgo.entity.UserAddress;
import java.util.List;

public interface AddressService {
    List<UserAddress> getByUserId(Long userId);

    UserAddress create(AddressDto.SaveRequest request);

    UserAddress update(Long id, AddressDto.SaveRequest request);

    void delete(Long id, Long userId);

    UserAddress setDefault(Long id, Long userId);
}
