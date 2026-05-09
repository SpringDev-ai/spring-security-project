package com.example.user_app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.user_app.dto.LoginRequest;
import com.example.user_app.dto.LoginResponse;
import com.example.user_app.entity.User;
import com.example.user_app.service.UserService;
import com.example.user_app.util.JwtUtils;

/**
 * Controller for handling user authentication operations (registration and login).
 */
@RestController
@RequestMapping("/auth")
public class UserAuthController {
	
	@Autowired
	private UserService userService;

	
	/**
	 * Registers a new user.
	 *
	 * @param user The user details from the request body.
	 * @return A success or error message string.
	 */
	@PostMapping("/register")
	public String registerUser(@RequestBody User user) {
		return userService.registerUser(user);
	}

	/**
	 * Authenticates a user and generates a JWT token.
	 *
	 * @param loginRequest The login credentials (email and password).
	 * @return A ResponseEntity containing the JWT token.
	 */
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
		String jwt = userService.login(loginRequest.getEmail(),loginRequest.getPassword());
		return ResponseEntity.ok(jwt);
	}
}
