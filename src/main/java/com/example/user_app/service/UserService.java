package com.example.user_app.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.user_app.dto.LoginRequest;
import com.example.user_app.dto.LoginResponse;
import com.example.user_app.entity.User;
import com.example.user_app.repository.UserRepository;
import com.example.user_app.util.JwtUtils;
import com.example.user_app.util.Role;

/**
 * Service class for handling user-related business logic.
 */
@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private JwtUtils jwtUtils;

	/**
	 * Registers a new user. Checks if the email already exists, sets a default
	 * role, encodes the password, and saves the user.
	 *
	 * @param user The user object containing registration details.
	 * @return A success or error message.
	 */
	public String registerUser(User user) {

		return userRepository.findByEmail(user.getEmail())
				.map(existingUser -> "User with email " + user.getEmail() + " already exists").orElseGet(() -> {
					user.setRole(Role.ROLE_USER.toString()); // Set default role
					// Encode the raw password before saving
					user.setPassword(passwordEncoder.encode(user.getPassword()));
					userRepository.save(user);
					return "User registered successfully";
				});
	}

	/**
	 * Finds a user profile by their email address.
	 *
	 * @param email The email address of the user.
	 * @return The User entity.
	 * @throws RuntimeException if the user is not found.
	 */
	public User findUserProfile(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found with email: " + email));
	}

	public String login(String email, String password) {
		// 1. Authenticate the user credentials using the AuthenticationManager
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(email, password));

		// 2. If authentication is successful, get the user details
		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		String role = userDetails.getAuthorities().iterator().next().getAuthority();

		// 3. Generate the JWT token
		String jwt = jwtUtils.generateToken(userDetails.getUsername(), role);

		// 4. Return the token wrapped in a LoginResponse DTO
		return jwt;
	}

}
