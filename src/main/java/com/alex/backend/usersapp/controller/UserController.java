package com.alex.backend.usersapp.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alex.backend.usersapp.models.dto.UserDto;
import com.alex.backend.usersapp.models.entities.User;
import com.alex.backend.usersapp.models.request.UsersRequest;
import com.alex.backend.usersapp.services.clases.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/users")
@CrossOrigin(originPatterns = "*")
public class UserController {
	@Autowired
	private UserService service;

	@GetMapping
	public List<UserDto> list(){
		return service.findAll();
	}

	@GetMapping("/{id}")
	public ResponseEntity<?> show(@PathVariable  Long id) {
		Optional<UserDto> userOptional =  service.findById(id);
		if(userOptional.isPresent()) {
			return ResponseEntity.ok(userOptional.orElseThrow());
		}
		return ResponseEntity.notFound().build();
	}

	@PostMapping
	public ResponseEntity<?> create(@Valid @RequestBody User user, BindingResult result) {
		if(result.hasErrors()) { 
			return validation(result);
		}
		return ResponseEntity.status(HttpStatus.CREATED).body(service.save(user));
	}

	
	@PutMapping("/{id}")
	public ResponseEntity<?> update(@Valid @RequestBody UsersRequest user, BindingResult result, @PathVariable Long id){
		if(result.hasErrors()) { 
			return validation(result);
		}
		
		Optional<UserDto> optional = service.update(user,id);
		if(optional.isPresent()) {
			return ResponseEntity.status(HttpStatus.CREATED).body(optional.orElseThrow());
		}
		return ResponseEntity.notFound().build();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<?> remove(@PathVariable Long id){
		Optional<UserDto> userGet = service.findById(id);
		if(userGet.isPresent()) {
			service.remove(id);
			return ResponseEntity.noContent().build(); //204
		}
		return ResponseEntity.notFound().build(); //404
	}
	
	private ResponseEntity<?> validation(BindingResult result) {
		Map<String,String> errors = new HashMap<String, String>(); 
		result.getFieldErrors().forEach(err -> { 
			errors.put(err.getField(), "El campo " + err.getField() + " "+ err.getDefaultMessage());
		});
		
		return ResponseEntity.badRequest().body(errors);
		
	}

}
