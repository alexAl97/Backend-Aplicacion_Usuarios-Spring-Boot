package com.alex.backend.userapp.models.dto.mapper;

import com.alex.backend.usersapp.models.dto.UserDto;
import com.alex.backend.usersapp.models.entities.User;

public class DtoMapperUser {

	private User user;
	
	private DtoMapperUser() {
	}
	
	public static DtoMapperUser builder() {
		return new DtoMapperUser();
	}

	public DtoMapperUser setUser(User user) {
		this.user = user;
		return this;
	}
	
	public UserDto build() {
		if(user == null) {
			throw new RuntimeException("Se debe de pasar el entity user ");
		}
		
		return new UserDto(this.user.getId(), user.getUsername(), user.getEmail());
	}
	
	
}
