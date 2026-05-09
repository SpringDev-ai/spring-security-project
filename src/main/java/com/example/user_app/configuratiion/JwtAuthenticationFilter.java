package com.example.user_app.configuratiion;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.user_app.service.UserDetailsServiceImpl;
import com.example.user_app.util.JwtUtils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filter that intercepts incoming HTTP requests to validate JWT tokens.
 * It extends OncePerRequestFilter to guarantee a single execution per request dispatch.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	@Autowired
	private JwtUtils jwtUtils;

	@Autowired
	private UserDetailsServiceImpl userDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		final String authHeader = request.getHeader("Authorization");
		final String jwt;
		final String userEmail;

		// 1. Check if Authorization header exists and starts with "Bearer "
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		// 2. Extract the token
		jwt = authHeader.substring(7);

		try {
			// 3. Extract username from token
			userEmail = jwtUtils.extractUsername(jwt);

			// 4. If username is not null and no user is currently authenticated in the SecurityContext
			if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				
				// 5. Load user details from database
				UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

				// 6. Validate the token
				if (jwtUtils.validateToken(jwt, userDetails.getUsername())) {
					
					// 7. Create Authentication token and set it in SecurityContext
					UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
							userDetails,
							null,
							userDetails.getAuthorities()
					);
					authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(authToken);
				}
			}
		} catch (Exception e) {
			// If token is invalid or expired, clear context or simply let it fail authentication
			logger.error("Cannot set user authentication: {}", e);
		}

		// 8. Continue the filter chain
		filterChain.doFilter(request, response);
	}
}
