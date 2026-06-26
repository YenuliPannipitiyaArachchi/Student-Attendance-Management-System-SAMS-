package com.sams.service;

import com.sams.dao.UserDAO;
import com.sams.dao.UserDAOImpl;
import com.sams.model.User;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {
	private final UserDAO userDAO;

	public UserServiceImpl() {
		this(new UserDAOImpl());
	}

	public UserServiceImpl(UserDAO userDAO) {
		this.userDAO = userDAO;
	}

	@Override
	public int save(User user) {
		validateUser(user, false);
		return userDAO.save(user);
	}

	@Override
	public boolean update(User user) {
		validateUser(user, true);
		return userDAO.update(user);
	}

	@Override
	public boolean deleteById(int id) {
		return userDAO.deleteById(id);
	}

	@Override
	public Optional<User> findById(int id) {
		return userDAO.findById(id);
	}

	@Override
	public Optional<User> findByUsername(String username) {
		if (username == null || username.isBlank()) {
			return Optional.empty();
		}
		return userDAO.findByUsername(username.trim());
	}

	@Override
	public Optional<User> authenticate(String username, String password) {
		if (username == null || password == null) {
			return Optional.empty();
		}
		return findByUsername(username)
				.filter(user -> password.equals(user.getPassword()));
	}

	@Override
	public List<User> findAll() {
		return userDAO.findAll();
	}

	private void validateUser(User user, boolean requireId) {
		if (user == null) {
			throw new IllegalArgumentException("User is required");
		}
		if (requireId && user.getId() == null) {
			throw new IllegalArgumentException("User id is required");
		}
		if (user.getUsername() == null || user.getUsername().isBlank()) {
			throw new IllegalArgumentException("Username is required");
		}
		if (user.getPassword() == null || user.getPassword().isBlank()) {
			throw new IllegalArgumentException("Password is required");
		}
		if (user.getRole() == null) {
			throw new IllegalArgumentException("Role is required");
		}
	}
}
