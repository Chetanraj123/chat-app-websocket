package com.websocket.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.websocket.model.ChatMessage;
import com.websocket.repository.ChatMessageRepository;
import com.websocket.service.UserService;

@Controller
public class ChatController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private ChatMessageRepository chatMessageRepository;
	
	@Autowired
	private SimpMessagingTemplate simpMessagingTemplate;
	
	@MessageMapping("/chat.addUser") //Websocket destination
	@SendTo("/topic/public") 			//web channel
	public ChatMessage addUser(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
		if(userService.userExists(chatMessage.getSender())) {
			
			//store username in session
			headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
			userService.setUserOnlineStatus(chatMessage.getSender(), true);
			
			System.out.println("User added Successfully "+ chatMessage.getSender()+ "with session Id "+ headerAccessor.getSessionId() );
			
			chatMessage.setTimeStamp(LocalDateTime.now());
			if(chatMessage.getContent()==null) {
				chatMessage.setContent("");
			}
			
			ChatMessage saved = chatMessageRepository.save(chatMessage);
			
			return saved;
		}
		return null;
	}
	
	
	@MessageMapping("/chat.sendMessage")
	@SendTo("/topic/public")
	public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
		System.out.println("Received message from: " + chatMessage.getSender()); // 👈 Add this
		if(userService.userExists(chatMessage.getSender())) {
			if(chatMessage.getTimeStamp()==null) {
				chatMessage.setTimeStamp(LocalDateTime.now());
			}
			
			if(chatMessage.getContent()==null) {
				chatMessage.setContent("");
			}
			
			return chatMessageRepository.save(chatMessage);
		}
		return null;
		
	}
	
	@MessageMapping("/chat.sendPrivateMessage")
	public void sendPrivateMessage(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
		
		System.out.println("Send Private message api call..");
		
		if(userService.userExists(chatMessage.getSender()) && userService.userExists(chatMessage.getRecipient())) {
			
			if(chatMessage.getTimeStamp() == null) {
				chatMessage.setTimeStamp(LocalDateTime.now());
			}
			
			if(chatMessage.getContent()==null) {
				chatMessage.setContent("");
			}
			
			chatMessage.setType(ChatMessage.MessageType.PRIVATE_MESSAGE);
			
			ChatMessage savedMessage = chatMessageRepository.save(chatMessage);
			System.out.println("Message saved successfully with Id "+savedMessage.getId());
			
			try {
				String recepientDestination = "/user/"+chatMessage.getRecipient()+"/queue/private";
				System.out.println("Sendign message to recepient destination "+recepientDestination);
				simpMessagingTemplate.convertAndSend(recepientDestination, savedMessage);
				
				String senderDestination = "/user/"+chatMessage.getSender()+"/queue/private";
				System.out.println("Sendign messge to sender destination "+senderDestination);
				simpMessagingTemplate.convertAndSend(senderDestination, savedMessage);
			} catch (MessagingException e) {
				System.out.println("Error occured while sending the message "+e.getMessage());
				e.printStackTrace();
			}
		}else {
			System.out.println("Error: Sender "+chatMessage.getSender()+" or recepient "+chatMessage.getRecipient()+" doesn't exist");
		}
		
	}
	
}
