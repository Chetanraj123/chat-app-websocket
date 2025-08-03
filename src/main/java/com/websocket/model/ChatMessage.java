package com.websocket.model;

import java.awt.TrayIcon.MessageType;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class ChatMessage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String content;
	
	private String sender;
	
	private String recipient;
	
	private String color;
	
	@Column(nullable = false)
	private LocalDateTime timeStamp;
	
	@Enumerated(EnumType.STRING)
	private MessageType type;
	
	public enum MessageType{
		CHAT, PRIVATE_MESSAGE,JOIN,LEAVE, TYPING
	}

	public ChatMessage() {
		super();
	}

	public ChatMessage(Long id, String content, String sender, String recipient, String color, LocalDateTime timeStamp,
			MessageType type) {
		super();
		this.id = id;
		this.content = content;
		this.sender = sender;
		this.recipient = recipient;
		this.color = color;
		this.timeStamp = timeStamp;
		this.type = type;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getSender() {
		return sender;
	}

	public void setSender(String sender) {
		this.sender = sender;
	}

	public String getRecipient() {
		return recipient;
	}

	public void setRecipient(String recipient) {
		this.recipient = recipient;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public LocalDateTime getTimeStamp() {
		return timeStamp;
	}

	public void setTimeStamp(LocalDateTime timeStamp) {
		this.timeStamp = timeStamp;
	}

	public MessageType getType() {
		return type;
	}

	public void setType(MessageType type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return "ChatMessage [id=" + id + ", content=" + content + ", sender=" + sender + ", recipient=" + recipient
				+ ", color=" + color + ", timeStamp=" + timeStamp + ", type=" + type + "]";
	}
	
	
}
