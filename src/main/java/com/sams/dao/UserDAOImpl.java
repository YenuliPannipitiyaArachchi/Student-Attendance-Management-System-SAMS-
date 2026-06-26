package com.sams.dao;

import com.sams.model.Role;
import com.sams.model.User;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAOImpl implements UserDAO {
	private static final String INSERT_SQL = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
	private static final String UPDATE_SQL = "UPDATE users SET username = ?, password = ?, role = ? WHERE id = ?";
	private static final String DELETE_SQL = "DELETE FROM users WHERE id = ?";
	private static final String SELECT_BY_ID_SQL = "SELECT id, username, password, role FROM users WHERE id = ?";
	private static final String SELECT_BY_USERNAME_SQL = "SELECT id, username, password, role FROM users WHERE username = ?";
	private static final String SELECT_ALL_SQL = "SELECT id, username, password, role FROM users ORDER BY id";

	@Override
	public int save(User user) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
						Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, user.getUsername());
			statement.setString(2, user.getPassword());
			statement.setString(3, user.getRole() != null ? user.getRole().name() : null);
			statement.executeUpdate();

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					int id = generatedKeys.getInt(1);
					user.setId(id);
					return id;
				}
			}
			return 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save user", exception);
		}
	}

	@Override
	public boolean update(User user) {
		if (user.getId() == null) {
			return false;
		}
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
			statement.setString(1, user.getUsername());
			statement.setString(2, user.getPassword());
			statement.setString(3, user.getRole() != null ? user.getRole().name() : null);
			statement.setInt(4, user.getId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to update user", exception);
		}
	}

	@Override
	public boolean deleteById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, id);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete user", exception);
		}
	}

	@Override
	public Optional<User> findById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {
			statement.setInt(1, id);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(mapRow(resultSet));
				}
				return Optional.empty();
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to find user by id", exception);
		}
	}

	@Override
	public Optional<User> findByUsername(String username) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_USERNAME_SQL)) {
			statement.setString(1, username);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(mapRow(resultSet));
				}
				return Optional.empty();
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to find user by username", exception);
		}
	}

	@Override
	public List<User> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<User> users = new ArrayList<>();
			while (resultSet.next()) {
				users.add(mapRow(resultSet));
			}
			return users;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch users", exception);
		}
	}

	private User mapRow(ResultSet resultSet) throws SQLException {
		return new User(
				resultSet.getInt("id"),
				resultSet.getString("username"),
				resultSet.getString("password"),
				Role.valueOf(resultSet.getString("role")));
	}
}
