package com.websocket.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpHeaders;

import com.websocket.dto.LoginRequestDTO;
import com.websocket.dto.LoginResponseDTO;
import com.websocket.dto.RegisterRequestsDTO;
import com.websocket.dto.UserDTO;
import com.websocket.jwt.JwtService;
import com.websocket.model.User;
import com.websocket.repository.UserRepository;

@Service
public class AuthenticationService {

	@Autowired 
	private UserRepository userRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	public UserDTO signup(RegisterRequestsDTO registerRequestsDTO) {
		if(userRepository.findByUsername(registerRequestsDTO.getUsername()).isPresent()) {
			throw new RuntimeException("User is already in use");
		}
		
		User user = new User();
		user.setUsername(registerRequestsDTO.getUsername());
		user.setPassword(passwordEncoder.encode(registerRequestsDTO.getPassword()));
		user.setEmail(registerRequestsDTO.getEmail());
		
		User saveduser = userRepository.save(user);
		return convertToUserDTO(saveduser);
	}
	
	public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
		
		User user = userRepository.findByUsername(loginRequestDTO.getUserDTO().getUsername())
				.orElseThrow(()-> new RuntimeException("Username not found"));
		
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequestDTO.getUserDTO().getUsername(), loginRequestDTO.getUserDTO().getPassword()));
		
		String jwtToken = jwtService.generateToken(user); 
		
		return LoginResponseDTO.builder()
				.token(jwtToken)
				.userDTO(convertToUserDTO(user))
				.build();
	}
	
	public ResponseEntity<String> logout(){
		ResponseCookie responseCookie = ResponseCookie.from("JWT","")
				.httpOnly(true)
				.secure(true)
				.path("/")
				.maxAge(0)
				.sameSite("Strict")
				.build();
		
		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, responseCookie.toString())
				.body("Logged out successfully");
	}
	
	public Map<String, Object> getOnlineUsers() {
	    List<User> userList = userRepository.findByIsOnlineTrue();
	    Map<String, Object> onlineUsers = userList.stream()
	            .collect(Collectors.toMap(User::getUsername, user -> user));
	    return onlineUsers;
	}

	
	public UserDTO convertToUserDTO(User user) {
		UserDTO userDTO = new UserDTO();
		userDTO.setEmail(user.getEmail());
		userDTO.setUsername(user.getUsername());
		userDTO.setEmail(user.getEmail());
		
		return userDTO;
	}
}
