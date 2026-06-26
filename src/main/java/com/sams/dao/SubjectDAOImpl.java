package com.sams.dao;

import com.sams.model.Subject;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SubjectDAOImpl implements SubjectDAO {
	private static final String INSERT_SQL = "INSERT INTO subjects (name, course_id) VALUES (?, ?)";
	private static final String UPDATE_SQL = "UPDATE subjects SET name = ?, course_id = ? WHERE id = ?";
	private static final String DELETE_SQL = "DELETE FROM subjects WHERE id = ?";
	private static final String SELECT_BY_ID_SQL = "SELECT id, name, course_id FROM subjects WHERE id = ?";
	private static final String SELECT_BY_NAME_AND_COURSE_SQL = "SELECT id, name, course_id FROM subjects WHERE name = ? AND course_id = ?";
	private static final String SELECT_ALL_SQL = "SELECT id, name, course_id FROM subjects ORDER BY id";
	private static final String SELECT_BY_COURSE_ID_SQL = "SELECT id, name, course_id FROM subjects WHERE course_id = ? ORDER BY id";

	@Override
	public int save(Subject subject) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
						Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, subject.getName());
			if (subject.getCourseId() == null) {
				statement.setNull(2, java.sql.Types.INTEGER);
			} else {
				statement.setInt(2, subject.getCourseId());
			}
			statement.executeUpdate();

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					int id = generatedKeys.getInt(1);
					subject.setId(id);
					return id;
				}
			}
			return 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save subject", exception);
		}
	}

	@Override
	public boolean update(Subject subject) {
		if (subject.getId() == null) {
			return false;
		}
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
			statement.setString(1, subject.getName());
			if (subject.getCourseId() == null) {
				statement.setNull(2, java.sql.Types.INTEGER);
			} else {
				statement.setInt(2, subject.getCourseId());
			}
			statement.setInt(3, subject.getId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to update subject", exception);
		}
	}

	@Override
	public boolean deleteById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, id);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete subject", exception);
		}
	}

	@Override
	public Optional<Subject> findById(int id) {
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
			throw new RuntimeException("Failed to find subject by id", exception);
		}
	}

	@Override
	public Optional<Subject> findByNameAndCourseId(String name, int courseId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_NAME_AND_COURSE_SQL)) {
			statement.setString(1, name);
			statement.setInt(2, courseId);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(mapRow(resultSet));
				}
				return Optional.empty();
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to find subject by name and course", exception);
		}
	}

	@Override
	public List<Subject> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<Subject> subjects = new ArrayList<>();
			while (resultSet.next()) {
				subjects.add(mapRow(resultSet));
			}
			return subjects;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch subjects", exception);
		}
	}

	@Override
	public List<Subject> findByCourseId(int courseId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_COURSE_ID_SQL)) {
			statement.setInt(1, courseId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<Subject> subjects = new ArrayList<>();
				while (resultSet.next()) {
					subjects.add(mapRow(resultSet));
				}
				return subjects;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch subjects by course", exception);
		}
	}

	private Subject mapRow(ResultSet resultSet) throws SQLException {
		return new Subject(
				resultSet.getInt("id"),
				resultSet.getString("name"),
				resultSet.getInt("course_id"));
	}
}
