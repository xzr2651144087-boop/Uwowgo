package com.example.uwowgo.service;

import com.example.uwowgo.common.PageResult;
import com.example.uwowgo.dto.UserDto;
import com.example.uwowgo.vo.UserVo;

public interface UserService {
    PageResult<UserVo.UserInfo> getUsers(String keyword, String role, Integer status, int page, int size);

    UserVo.UserInfo getUser(Long id);

    UserVo.UserInfo createUser(UserDto.SaveRequest request);

    UserVo.UserInfo updateUser(Long id, UserDto.SaveRequest request);

    void deleteUser(Long id);

    void updateStatus(Long id, Integer status);
}
