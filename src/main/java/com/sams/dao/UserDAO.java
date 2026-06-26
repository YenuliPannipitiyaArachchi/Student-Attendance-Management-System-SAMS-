package com.sams.dao;

import com.sams.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDAO {
	int save(User user);

	boolean update(User user);

	boolean deleteById(int id);

	Optional<User> findById(int id);

	Optional<User> findByUsername(String username);

	List<User> findAll();
}
