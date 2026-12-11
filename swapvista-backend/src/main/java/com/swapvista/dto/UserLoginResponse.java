package com.swapvista.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserLoginResponse extends CommonApiResponse {

	private UserDto user;

	private String jwtToken;

	private String refreshToken;

}
