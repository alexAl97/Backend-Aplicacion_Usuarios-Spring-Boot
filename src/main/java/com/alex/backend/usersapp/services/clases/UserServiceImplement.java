package com.alex.backend.usersapp.services.clases;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alex.backend.userapp.models.dto.mapper.DtoMapperUser;
import com.alex.backend.usersapp.models.dto.UserDto;
import com.alex.backend.usersapp.models.entities.Role;
import com.alex.backend.usersapp.models.entities.User;
import com.alex.backend.usersapp.models.request.UsersRequest;
import com.alex.backend.usersapp.repositories.clases.RoleRepository;
import com.alex.backend.usersapp.repositories.clases.UsersRepository;

@Service
public class UserServiceImplement implements UserService {

	@Autowired
	private UsersRepository userRepository;
	
	@Autowired
	private RoleRepository roleRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	@Transactional(readOnly = true)
	public List<UserDto> findAll() {
		List<User> users = (List<User>) userRepository.findAll();
		return users
				.stream()
				.map(user -> DtoMapperUser.builder().setUser(user).build())
				.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<UserDto> findById(Long id) {
		return userRepository.findById(id).map( user ->
				DtoMapperUser.
				builder().
				setUser(user)
				.build()
			);
	}

	@Override
	@Transactional()
	public UserDto save(User user) {
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		Optional<Role> optionalRole = roleRepository.findByname("ROLE_USER"); 
		
		List<Role> roles = new ArrayList<Role>(); 
		
		if(optionalRole.isPresent()) {
			roles.add(optionalRole.orElseThrow());
		}
		user.setRoles(roles);
		
		return DtoMapperUser.builder().setUser(userRepository.save(user)).build();
				
				
	}

	@Override
	@Transactional()
	public void remove(Long id) {
		 userRepository.deleteById(id);
	}

	@Override
	@Transactional()
	public Optional<UserDto> update(UsersRequest user, Long id) {
		Optional<User> optional =  userRepository.findById(id);
		User userOptional = null;
		if(optional.isPresent()) {
			User userBusqueda = optional.orElseThrow();
			userBusqueda.setUsername(user.getUsername());
			userBusqueda.setEmail(user.getEmail());
			userOptional = userRepository.save(userBusqueda);
		}
		return Optional.ofNullable(DtoMapperUser.builder().setUser(userOptional).build());
	}



}
