package com.example.uwowgo.service.impl;

import com.example.uwowgo.common.BusinessException;
import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.UserDto;
import com.example.uwowgo.entity.User;
import com.example.uwowgo.repository.UserRepository;
import com.example.uwowgo.service.UserService;
import com.example.uwowgo.vo.UserVo;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public PageResult<UserVo.UserInfo> getUsers(String keyword, String role, Integer status, int page, int size) {
        Specification<User> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String likeValue = "%" + keyword.trim() + "%";
                predicates.add(cb.or(
                    cb.like(root.get("username"), likeValue),
                    cb.like(root.get("nickname"), likeValue),
                    cb.like(root.get("phone"), likeValue)
                ));
            }
            if (StringUtils.hasText(role)) {
                predicates.add(cb.equal(root.get("role"), role));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Page<UserVo.UserInfo> result = userRepository.findAll(
                specification,
                PageRequest.of(Math.max(page, 1) - 1, size, Sort.by(Sort.Direction.DESC, "id"))
            )
            .map(this::toVo);
        return PageResult.of(result);
    }

    @Override
    public UserVo.UserInfo getUser(Long id) {
        return toVo(getEntity(id));
    }

    @Override
    @Transactional
    public UserVo.UserInfo createUser(UserDto.SaveRequest request) {
        validateUnique(null, request.username(), request.phone());
        User saved = userRepository.save(User.builder()
            .username(request.username().trim())
            .password(request.password())
            .nickname(trimToNull(request.nickname()))
            .phone(trimToNull(request.phone()))
            .email(trimToNull(request.email()))
            .role(request.role().trim())
            .status(request.status())
            .build());
        return toVo(saved);
    }

    @Override
    @Transactional
    public UserVo.UserInfo updateUser(Long id, UserDto.SaveRequest request) {
        User user = getEntity(id);
        validateUnique(id, request.username(), request.phone());
        user.setUsername(request.username().trim());
        user.setPassword(request.password());
        user.setNickname(trimToNull(request.nickname()));
        user.setPhone(trimToNull(request.phone()));
        user.setEmail(trimToNull(request.email()));
        user.setRole(request.role().trim());
        user.setStatus(request.status());
        return toVo(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = getEntity(id);
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new BusinessException("默认管理员账号不允许删除");
        }
        userRepository.delete(user);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        User user = getEntity(id);
        if ("admin".equalsIgnoreCase(user.getUsername()) && status == 0) {
            throw new BusinessException("默认管理员账号不允许禁用");
        }
        user.setStatus(status);
        userRepository.save(user);
    }

    private User getEntity(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new BusinessException("用户不存在"));
    }

    private void validateUnique(Long id, String username, String phone) {
        boolean usernameExists = id == null
            ? userRepository.existsByUsername(username)
            : userRepository.existsByUsernameAndIdNot(username, id);
        if (usernameExists) {
            throw new BusinessException("用户名已存在");
        }

        if (StringUtils.hasText(phone)) {
            boolean phoneExists = id == null
                ? userRepository.existsByPhone(phone)
                : userRepository.existsByPhoneAndIdNot(phone, id);
            if (phoneExists) {
                throw new BusinessException("手机号已存在");
            }
        }
    }

    private UserVo.UserInfo toVo(User user) {
        return new UserVo.UserInfo(
            user.getId(),
            user.getUsername(),
            user.getNickname(),
            user.getPhone(),
            user.getEmail(),
            user.getRole(),
            user.getStatus(),
            user.getCreatedAt()
        );
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
