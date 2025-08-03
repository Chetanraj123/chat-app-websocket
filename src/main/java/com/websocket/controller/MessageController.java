package com.websocket.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.websocket.model.ChatMessage;
import com.websocket.model.ChatMessage.MessageType;
import com.websocket.repository.ChatMessageRepository;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

	@Autowired
	private ChatMessageRepository chatMessageRepository;
	
	@GetMapping("/private")
	public ResponseEntity<List<ChatMessage>> getPrivateMessages(@RequestParam String user1, @RequestParam String user2){
		
		List<ChatMessage> messages = chatMessageRepository.findPrivateMessagesBetweenTwoUsers(user1, user2);
		return ResponseEntity.ok(messages);
	}
	
	 @GetMapping("/public")
	    public ResponseEntity<List<ChatMessage>> getPublicMessages() {
	        List<ChatMessage> messages = chatMessageRepository.findByType(MessageType.CHAT); // 👈 Uses public chat type
	        return ResponseEntity.ok(messages);
	    }
	
}
