package com.example.user_app.configuratiion;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security Configuration class.
 * Configures password encoding, authentication manager, and HTTP security filter chains.
 */
@Configuration
public class SecurityConfig {

	@Autowired
	private JwtAuthenticationFilter jwtAuthenticationFilter;

	/**
	 * Configures BCrypt as the password encoder.
	 *
	 * @return PasswordEncoder bean.
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	/**
	 * Configures the AuthenticationManager.
	 *
	 * @param config AuthenticationConfiguration
	 * @return AuthenticationManager bean.
	 * @throws Exception if an error occurs.
	 */
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
	
	/**
	 * Configures the HTTP security filter chain.
	 * Disables CSRF, sets session management to stateless, defines authorization rules,
	 * and adds the custom JWT filter before the standard authentication filter.
	 *
	 * @param http HttpSecurity configuration builder
	 * @return SecurityFilterChain bean
	 * @throws Exception if an error occurs.
	 */
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		
		String[] userUrl= {"/course/**", "/users/**"};
		http.csrf(csrf -> csrf.disable())
				// We don't need sessions since we use JWT
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/auth/**").permitAll() // Publicly accessible endpoints (login, register)
						.requestMatchers("/admin/**").hasRole("ADMIN") // ROLE_ADMIN only endpoints
						.requestMatchers(userUrl).hasRole("USER") // Changed to match UserController
						.anyRequest().authenticated())
				.formLogin(form -> form.disable())
				.httpBasic(basic -> basic.disable());

		// Add our custom JWT filter before the default UsernamePasswordAuthenticationFilter
		http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

}
