package com.sproject.service;

import com.sproject.exceptions.UserException;
import com.sproject.payload.dto.UserDto;
import com.sproject.payload.response.AuthResponse;

public interface AuthService {

   AuthResponse signUp(UserDto userDto) throws UserException;
   AuthResponse login(UserDto userDto) throws UserException;



}
