package com.websocket.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.websocket.model.User;

import jakarta.transaction.Transactional;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{

	public boolean existsByUsername(String username);

	public Optional<User> findByUsername(String usename);
	
	List<User> findByIsOnlineTrue();
	
	@Transactional
	@Modifying
	@Query("UPDATE User u SET u.isOnline = :isOnline WHERE u.username = :username")
	public void updateUserOnlineStatus(@Param("username") String username, @Param("isOnline") boolean isOnline);
}
