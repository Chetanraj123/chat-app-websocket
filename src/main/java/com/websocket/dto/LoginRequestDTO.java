package com.websocket.dto;


public class LoginRequestDTO {

	private String token;
	private UserDTO userDTO;
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public UserDTO getUserDTO() {
		return userDTO;
	}
	public void setUserDTO(UserDTO userDTO) {
		this.userDTO = userDTO;
	}
	@Override
	public String toString() {
		return "LoginRequestDTO [token=" + token + ", userDTO=" + userDTO + "]";
	}
	
	
}
