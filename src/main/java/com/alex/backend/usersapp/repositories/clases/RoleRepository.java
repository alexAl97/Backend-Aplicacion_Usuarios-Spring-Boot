package com.alex.backend.usersapp.repositories.clases;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.alex.backend.usersapp.models.entities.Role;

public interface RoleRepository extends CrudRepository<Role, Long> {
	Optional<Role> findByname (String name);
	
}
