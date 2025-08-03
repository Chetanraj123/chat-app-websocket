package com.websocket.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

import com.websocket.model.User;
import com.websocket.repository.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private SimpMessageSendingOperations messagingTemplate;
	
	public boolean userExists(String username) {
		return userRepository.existsByUsername(username);
	}
	
	public void setUserOnlineStatus(String username, boolean isOnline) {
		userRepository.updateUserOnlineStatus(username, isOnline);
		
		// After update, fetch and send to /topic/online-users
		List<User> userList = userRepository.findByIsOnlineTrue();
		Map<String, Object> onlineUsers = userList.stream()
			.collect(Collectors.toMap(User::getUsername, user -> user.getUsername())); // Only username or DTO
		messagingTemplate.convertAndSend("/topic/online-users", onlineUsers);
	}
}
