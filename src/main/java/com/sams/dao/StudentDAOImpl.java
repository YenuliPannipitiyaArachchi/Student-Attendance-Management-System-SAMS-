package com.sams.dao;

import com.sams.model.Student;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDAOImpl implements StudentDAO {
	private static final String INSERT_SQL = "INSERT INTO students (name, reg_number, course_id, email, phone) VALUES (?, ?, ?, ?, ?)";
	private static final String UPDATE_SQL = "UPDATE students SET name = ?, reg_number = ?, course_id = ?, email = ?, phone = ? WHERE id = ?";
	private static final String DELETE_SQL = "DELETE FROM students WHERE id = ?";
	private static final String SELECT_BY_ID_SQL = "SELECT id, name, reg_number, course_id, email, phone FROM students WHERE id = ?";
	private static final String SELECT_BY_REG_NUMBER_SQL = "SELECT id, name, reg_number, course_id, email, phone FROM students WHERE reg_number = ?";
	private static final String SELECT_ALL_SQL = "SELECT id, name, reg_number, course_id, email, phone FROM students ORDER BY id";
	private static final String SELECT_BY_COURSE_ID_SQL = "SELECT id, name, reg_number, course_id, email, phone FROM students WHERE course_id = ? ORDER BY id";

	@Override
	public int save(Student student) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
						Statement.RETURN_GENERATED_KEYS)) {
			statement.setString(1, student.getName());
			statement.setString(2, student.getRegNumber());
			if (student.getCourseId() == null) {
				statement.setNull(3, java.sql.Types.INTEGER);
			} else {
				statement.setInt(3, student.getCourseId());
			}
			statement.setString(4, student.getEmail());
			statement.setString(5, student.getPhone());
			statement.executeUpdate();

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					int id = generatedKeys.getInt(1);
					student.setId(id);
					return id;
				}
			}
			return 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save student", exception);
		}
	}

	@Override
	public boolean update(Student student) {
		if (student.getId() == null) {
			return false;
		}
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
			statement.setString(1, student.getName());
			statement.setString(2, student.getRegNumber());
			if (student.getCourseId() == null) {
				statement.setNull(3, java.sql.Types.INTEGER);
			} else {
				statement.setInt(3, student.getCourseId());
			}
			statement.setString(4, student.getEmail());
			statement.setString(5, student.getPhone());
			statement.setInt(6, student.getId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to update student", exception);
		}
	}

	@Override
	public boolean deleteById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, id);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete student", exception);
		}
	}

	@Override
	public Optional<Student> findById(int id) {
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
			throw new RuntimeException("Failed to find student by id", exception);
		}
	}

	@Override
	public Optional<Student> findByRegNumber(String regNumber) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_REG_NUMBER_SQL)) {
			statement.setString(1, regNumber);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(mapRow(resultSet));
				}
				return Optional.empty();
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to find student by reg number", exception);
		}
	}

	@Override
	public List<Student> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<Student> students = new ArrayList<>();
			while (resultSet.next()) {
				students.add(mapRow(resultSet));
			}
			return students;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch students", exception);
		}
	}

	@Override
	public List<Student> findByCourseId(int courseId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_COURSE_ID_SQL)) {
			statement.setInt(1, courseId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<Student> students = new ArrayList<>();
				while (resultSet.next()) {
					students.add(mapRow(resultSet));
				}
				return students;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch students by course", exception);
		}
	}

	private Student mapRow(ResultSet resultSet) throws SQLException {
		return new Student(
				resultSet.getInt("id"),
				resultSet.getString("name"),
				resultSet.getString("reg_number"),
				resultSet.getInt("course_id"),
				resultSet.getString("email"),
				resultSet.getString("phone"));
	}
}
