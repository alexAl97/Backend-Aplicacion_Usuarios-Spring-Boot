package com.alex.backend.usersapp.services.clases;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import com.alex.backend.usersapp.repositories.clases.UsersRepository;

@Service
public class JpaUserDetailsService  implements UserDetailsService{
	@Autowired
	private UsersRepository usersRepository;
	
	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<com.alex.backend.usersapp.models.entities.User> userFind = usersRepository.getUserByUserName(username);
		
		if(!userFind.isPresent()) {
			throw new UsernameNotFoundException(String.format("Username no existe en el sistema!", username));
		}
		
		
		com.alex.backend.usersapp.models.entities.User user = userFind.orElseThrow();
		
		List<GrantedAuthority> authorities = user.getRoles()
											 .stream()
											 .map(role -> new SimpleGrantedAuthority(role.getName()))
											 .collect(Collectors.toList());
		
		
		return new User(user.getUsername(),
						user.getPassword(), 
						true, 
						true, 
						true,
						true, 
						authorities
						);
	}

}
