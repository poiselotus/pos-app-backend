package com.sproject.payload.response;

import com.sproject.payload.dto.UserDto;
import lombok.Data;

@Data
public class AuthResponse {

   private String jwt;
   private String message;
   private UserDto user;


}
