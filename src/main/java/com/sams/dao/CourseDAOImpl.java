package com.sams.dao;

import com.sams.model.Course;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseDAOImpl implements CourseDAO {
	private static final String INSERT_SQL = "INSERT INTO courses (name, description) VALUES (?, ?)";
	private static final String UPDATE_SQL = "UPDATE courses SET name = ?, description = ? WHERE id = ?";
	private static final String DELETE_SQL = "DELETE FROM courses WHERE id = ?";
	private static final String SELECT_BY_ID_SQL = "SELECT id, name, description FROM courses WHERE id = ?";
	private static final String SELECT_BY_NAME_SQL = "SELECT id, name, description FROM courses WHERE name = ?";
	private static final String SELECT_ALL_SQL = "SELECT id, name, description FROM courses ORDER BY id";

	@Override
	public int save(Course course) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
						Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, course.getName());
			statement.setString(2, course.getDescription());
			statement.executeUpdate();

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					int id = generatedKeys.getInt(1);
					course.setId(id);
					return id;
				}
			}
			return 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save course", exception);
		}
	}

	@Override
	public boolean update(Course course) {
		if (course.getId() == null) {
			return false;
		}
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
			statement.setString(1, course.getName());
			statement.setString(2, course.getDescription());
			statement.setInt(3, course.getId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to update course", exception);
		}
	}

	@Override
	public boolean deleteById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, id);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete course", exception);
		}
	}

	@Override
	public Optional<Course> findById(int id) {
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
			throw new RuntimeException("Failed to find course by id", exception);
		}
	}

	@Override
	public Optional<Course> findByName(String name) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_NAME_SQL)) {
			statement.setString(1, name);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(mapRow(resultSet));
				}
				return Optional.empty();
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to find course by name", exception);
		}
	}

	@Override
	public List<Course> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<Course> courses = new ArrayList<>();
			while (resultSet.next()) {
				courses.add(mapRow(resultSet));
			}
			return courses;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch courses", exception);
		}
	}

	private Course mapRow(ResultSet resultSet) throws SQLException {
		return new Course(
				resultSet.getInt("id"),
				resultSet.getString("name"),
				resultSet.getString("description"));
	}
}
