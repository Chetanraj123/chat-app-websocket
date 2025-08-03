package com.websocket.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {
	private String token;
	private UserDTO userDTO;
	
//	public LoginResponseDTO() {
//		super();
//	}
//	
//	public LoginResponseDTO(String token, UserDTO userDTO) {
//		super();
//		this.token = token;
//		this.userDTO = userDTO;
//	}
//
//	public String getToken() {
//		return token;
//	}
//	public void setToken(String token) {
//		this.token = token;
//	}
//	public UserDTO getUserDTO() {
//		return userDTO;
//	}
//	public void setUserDTO(UserDTO userDTO) {
//		this.userDTO = userDTO;
//	}
//	@Override
//	public String toString() {
//		return "LoginResponseDTO [token=" + token + ", userDTO=" + userDTO + "]";
//	}
	
	
}
