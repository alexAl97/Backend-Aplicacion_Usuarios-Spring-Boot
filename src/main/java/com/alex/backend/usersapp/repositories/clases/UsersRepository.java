package com.alex.backend.usersapp.repositories.clases;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.alex.backend.usersapp.models.entities.User;

public interface UsersRepository extends CrudRepository<User, Long> {
	Optional<User> findByUsername (String username);
	
	@Query("select u from User u  where u.username =?1 ")
	Optional<User> getUserByUserName(String username);
}
