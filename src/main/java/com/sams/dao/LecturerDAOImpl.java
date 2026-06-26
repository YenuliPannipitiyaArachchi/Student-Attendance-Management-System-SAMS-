package com.sams.dao;

import com.sams.model.Lecturer;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LecturerDAOImpl implements LecturerDAO {
	private static final String INSERT_SQL = "INSERT INTO lecturers (name, email, phone) VALUES (?, ?, ?)";
	private static final String UPDATE_SQL = "UPDATE lecturers SET name = ?, email = ?, phone = ? WHERE id = ?";
	private static final String DELETE_SQL = "DELETE FROM lecturers WHERE id = ?";
	private static final String SELECT_BY_ID_SQL = "SELECT id, name, email, phone FROM lecturers WHERE id = ?";
	private static final String SELECT_BY_EMAIL_SQL = "SELECT id, name, email, phone FROM lecturers WHERE email = ?";
	private static final String SELECT_ALL_SQL = "SELECT id, name, email, phone FROM lecturers ORDER BY id";

	@Override
	public int save(Lecturer lecturer) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
						Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, lecturer.getName());
			statement.setString(2, lecturer.getEmail());
			statement.setString(3, lecturer.getPhone());
			statement.executeUpdate();

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					int id = generatedKeys.getInt(1);
					lecturer.setId(id);
					return id;
				}
			}
			return 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save lecturer", exception);
		}
	}

	@Override
	public boolean update(Lecturer lecturer) {
		if (lecturer.getId() == null) {
			return false;
		}
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
			statement.setString(1, lecturer.getName());
			statement.setString(2, lecturer.getEmail());
			statement.setString(3, lecturer.getPhone());
			statement.setInt(4, lecturer.getId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to update lecturer", exception);
		}
	}

	@Override
	public boolean deleteById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, id);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete lecturer", exception);
		}
	}

	@Override
	public Optional<Lecturer> findById(int id) {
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
			throw new RuntimeException("Failed to find lecturer by id", exception);
		}
	}

	@Override
	public Optional<Lecturer> findByEmail(String email) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_EMAIL_SQL)) {
			statement.setString(1, email);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(mapRow(resultSet));
				}
				return Optional.empty();
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to find lecturer by email", exception);
		}
	}

	@Override
	public List<Lecturer> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<Lecturer> lecturers = new ArrayList<>();
			while (resultSet.next()) {
				lecturers.add(mapRow(resultSet));
			}
			return lecturers;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch lecturers", exception);
		}
	}

	private Lecturer mapRow(ResultSet resultSet) throws SQLException {
		return new Lecturer(
				resultSet.getInt("id"),
				resultSet.getString("name"),
				resultSet.getString("email"),
				resultSet.getString("phone"));
	}
}
