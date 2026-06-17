package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.dto.AddressDto;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.entity.UserAddress;
import com.example.uwowgo.repository.UserAddressRepository;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.AddressService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {
    private final UserAddressRepository userAddressRepository;
    private final UserRepository userRepository;

    @Override
    public List<UserAddress> getByUserId(Long userId) {
        ensureUser(userId);
        return userAddressRepository.findByUserIdOrderByIsDefaultDescIdDesc(userId);
    }

    @Override
    @Transactional
    public UserAddress create(AddressDto.SaveRequest request) {
        ensureUser(request.userId());
        if (request.isDefault() == 1 || userAddressRepository.findByUserIdOrderByIsDefaultDescIdDesc(request.userId()).isEmpty()) {
            userAddressRepository.clearDefaultByUserId(request.userId());
        }

        UserAddress address = UserAddress.builder()
            .userId(request.userId())
            .receiverName(request.receiverName())
            .receiverPhone(request.receiverPhone())
            .province(request.province())
            .city(request.city())
            .district(request.district())
            .detailAddress(request.detailAddress())
            .isDefault(request.isDefault() == 1 ? 1 : 0)
            .build();
        if (userAddressRepository.findByUserIdOrderByIsDefaultDescIdDesc(request.userId()).isEmpty()) {
            address.setIsDefault(1);
        }
        return userAddressRepository.save(address);
    }

    @Override
    @Transactional
    public UserAddress update(Long id, AddressDto.SaveRequest request) {
        ensureUser(request.userId());
        UserAddress address = getAddress(id, request.userId());
        if (request.isDefault() == 1) {
            userAddressRepository.clearDefaultByUserId(request.userId());
        }

        address.setReceiverName(request.receiverName());
        address.setReceiverPhone(request.receiverPhone());
        address.setProvince(request.province());
        address.setCity(request.city());
        address.setDistrict(request.district());
        address.setDetailAddress(request.detailAddress());
        address.setIsDefault(request.isDefault());
        return userAddressRepository.save(address);
    }

    @Override
    @Transactional
    public void delete(Long id, Long userId) {
        UserAddress address = getAddress(id, userId);
        userAddressRepository.delete(address);
        if (address.getIsDefault() == 1) {
            List<UserAddress> remaining = userAddressRepository.findByUserIdOrderByIsDefaultDescIdDesc(userId);
            if (!remaining.isEmpty()) {
                UserAddress next = remaining.get(0);
                next.setIsDefault(1);
                userAddressRepository.save(next);
            }
        }
    }

    @Override
    @Transactional
    public UserAddress setDefault(Long id, Long userId) {
        UserAddress address = getAddress(id, userId);
        userAddressRepository.clearDefaultByUserId(userId);
        address.setIsDefault(1);
        return userAddressRepository.save(address);
    }

    private UserAddress getAddress(Long id, Long userId) {
        return userAddressRepository.findByIdAndUserId(id, userId)
            .orElseThrow(() -> new BusinessException("地址不存在"));
    }

    private User ensureUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
