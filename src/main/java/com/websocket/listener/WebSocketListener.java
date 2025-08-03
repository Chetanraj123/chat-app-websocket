package com.websocket.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.websocket.model.ChatMessage;
import com.websocket.service.UserService;

@Component
public class WebSocketListener {

	//this is specifically for the connected or disconnected
	
	@Autowired
	private SimpMessageSendingOperations messageSendingOperations;
	
	@Autowired
	private UserService userService;
	
	private static final Logger logger = LoggerFactory.getLogger(WebSocketListener.class);
	
	@EventListener
	public void handleWebsocketConnectListener(SessionConnectedEvent event) {
		logger.info("Connected to websocket");
	}
	
	@EventListener
	public void handleWebsocketDisconnectListener(SessionDisconnectEvent event) {
		StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
		String username = headerAccessor.getSessionAttributes().get("username").toString();
		
		userService.setUserOnlineStatus(username, false);
		
		System.out.println("User Disconnected from Websocket..");
		
		ChatMessage chatMessage = new ChatMessage();
		chatMessage.setType(ChatMessage.MessageType.LEAVE);
		chatMessage.setSender(username);
		messageSendingOperations.convertAndSend("/topic/public", chatMessage);
		
	}
	
}
