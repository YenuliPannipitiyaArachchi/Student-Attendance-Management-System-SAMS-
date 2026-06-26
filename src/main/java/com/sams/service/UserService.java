package com.sams.service;

import com.sams.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
	int save(User user);

	boolean update(User user);

	boolean deleteById(int id);

	Optional<User> findById(int id);

	Optional<User> findByUsername(String username);

	Optional<User> authenticate(String username, String password);

	List<User> findAll();
}
