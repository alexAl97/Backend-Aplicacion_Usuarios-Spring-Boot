package com.alex.backend.usersapp.services.clases;
import java.util.List;
import java.util.Optional;

import com.alex.backend.usersapp.models.dto.UserDto;
import com.alex.backend.usersapp.models.entities.User;
import com.alex.backend.usersapp.models.request.UsersRequest;

public interface UserService {
	List<UserDto> findAll();
	Optional<UserDto> findById(Long id);
	UserDto save(User user);
	Optional<UserDto> update(UsersRequest user, Long id);
	void remove (Long id);
}
