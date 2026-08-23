package com.sproject.mapper;

import com.sproject.modal.User;
import com.sproject.payload.dto.UserDto;

public class UserMapper {
    public static UserDto toDTO(User savedUser) {
        UserDto userDto = new UserDto();
        userDto.setId(savedUser.getId());
        userDto.setFullName(savedUser.getFullName());
        userDto.setEmail(savedUser.getEmail());
        userDto.setRole(savedUser.getRole());
        userDto.setCreatedAt(savedUser.getCreatedAt());
        userDto.setUpdatedAt(savedUser.getUpdatedAt());
        userDto.setLastlogin(savedUser.getLastLogin());
        userDto.setPhone(savedUser.getPhone());
        userDto.setBranchId(savedUser.getBranch()!=null?savedUser.getBranch().getId():null);
        userDto.setStoreId(savedUser.getStore()!=null?savedUser.getStore().getId():null);

        return userDto;
    }

    public static User toEntity(UserDto userDto) {
        User createUser = new  User();
//        createUser.setId(userDto.getId());
        createUser.setEmail(userDto.getEmail());
        createUser.setFullName(userDto.getFullName());
        createUser.setRole(userDto.getRole());
        createUser.setCreatedAt(userDto.getCreatedAt());
        createUser.setUpdatedAt(userDto.getUpdatedAt());
        createUser.setLastLogin(userDto.getLastlogin());
        createUser.setPhone(userDto.getPhone());
        createUser.setPassword(userDto.getPassword());

        return createUser;
    }
}
