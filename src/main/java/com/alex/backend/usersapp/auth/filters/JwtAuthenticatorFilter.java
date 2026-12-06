package com.alex.backend.usersapp.auth.filters;

import java.io.IOException;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.alex.backend.usersapp.auth.TokenJwtConfig.*;
import com.alex.backend.usersapp.models.entities.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

public class JwtAuthenticatorFilter extends UsernamePasswordAuthenticationFilter{

	private AuthenticationManager authenticationManager;
	
	public JwtAuthenticatorFilter(AuthenticationManager authenticationManager) {
		this.authenticationManager = authenticationManager;
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException {
		User user = null; 
		String username = null; 
		String password = null; 
		
		try {
			user = new ObjectMapper().readValue(request.getInputStream(), User.class);
			username = user.getUsername(); 
			password = user.getPassword();
		} catch (JacksonException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		
		UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, password);
		
		return authenticationManager.authenticate(authToken);
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
			Authentication authResult) throws IOException, ServletException {
		String username = ((org.springframework.security.core.userdetails.User) authResult.getPrincipal()).getUsername();
		//String originalInput = TokenJwtConfig.SECRET_KEY +"."+ username;
		//String token = Base64.getEncoder().encodeToString( originalInput.getBytes()); 
		
		Collection<? extends GrantedAuthority> roles = authResult.getAuthorities();
		boolean isAdmin = roles.stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN"));
		Claims claims = Jwts.claims(). 
						add("authorities", new ObjectMapper().writeValueAsString(roles)).
						add("isAdmin", isAdmin).
						add("username", username)
						.build(); 
		
		String token = Jwts.builder()
					   .claims(claims)
					   .subject(username).
					   signWith(SECRET_KEY). 
					   expiration(new Date(System.currentTimeMillis() + 3600000))
					   .compact();		
		response.addHeader(HEADER_AUTORIZATION, PREFIX_TOKEN +  token);
		
		Map<String,Object> body = new HashMap<>(); 
		body.put("token", token);
		body.put("message", String.format("Hola %s, has inciado sesion con exito!", username));
		body.put("username", username);
		
		response.getWriter().write(new ObjectMapper().writeValueAsString(body));
		response.setStatus(200);
		response.setContentType("application/json");
	}

	@Override
	protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException failed) throws IOException, ServletException {
		Map<String, Object> body = new HashMap<>(); 
		body.put("message", "Error en la autenticacion username o password incorrecto!");
		body.put("error", failed.getMessage());
		
		response.getWriter().write(new  ObjectMapper().writeValueAsString(body));
		response.setStatus(401);
		response.setContentType("application/json");
	}

}
