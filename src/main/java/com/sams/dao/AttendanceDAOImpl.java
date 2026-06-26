package com.sams.dao;

import com.sams.model.Attendance;
import com.sams.model.AttendanceStatus;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AttendanceDAOImpl implements AttendanceDAO {
	private static final String INSERT_SQL = "INSERT INTO attendance (class_session_id, student_id, status) VALUES (?, ?, ?)";
	private static final String UPDATE_SQL = "UPDATE attendance SET class_session_id = ?, student_id = ?, status = ? WHERE id = ?";
	private static final String DELETE_SQL = "DELETE FROM attendance WHERE id = ?";
	private static final String SELECT_BY_ID_SQL = "SELECT id, class_session_id, student_id, status FROM attendance WHERE id = ?";
	private static final String SELECT_ALL_SQL = "SELECT id, class_session_id, student_id, status FROM attendance ORDER BY id";
	private static final String SELECT_BY_CLASS_SESSION_SQL = "SELECT id, class_session_id, student_id, status FROM attendance WHERE class_session_id = ? ORDER BY student_id";
	private static final String SELECT_BY_STUDENT_SQL = "SELECT id, class_session_id, student_id, status FROM attendance WHERE student_id = ? ORDER BY class_session_id";

	@Override
	public int save(Attendance attendance) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
						Statement.RETURN_GENERATED_KEYS)) {
			statement.setInt(1, attendance.getClassSessionId());
			statement.setInt(2, attendance.getStudentId());
			statement.setString(3, attendance.getStatus() != null ? attendance.getStatus().name() : null);
			statement.executeUpdate();

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					int id = generatedKeys.getInt(1);
					attendance.setId(id);
					return id;
				}
			}
			return 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save attendance", exception);
		}
	}

	@Override
	public boolean update(Attendance attendance) {
		if (attendance.getId() == null) {
			return false;
		}
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
			statement.setInt(1, attendance.getClassSessionId());
			statement.setInt(2, attendance.getStudentId());
			statement.setString(3, attendance.getStatus() != null ? attendance.getStatus().name() : null);
			statement.setInt(4, attendance.getId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to update attendance", exception);
		}
	}

	@Override
	public boolean deleteById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, id);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete attendance", exception);
		}
	}

	@Override
	public Optional<Attendance> findById(int id) {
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
			throw new RuntimeException("Failed to find attendance by id", exception);
		}
	}

	@Override
	public List<Attendance> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<Attendance> attendances = new ArrayList<>();
			while (resultSet.next()) {
				attendances.add(mapRow(resultSet));
			}
			return attendances;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch attendance records", exception);
		}
	}

	@Override
	public List<Attendance> findByClassSessionId(int classSessionId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_CLASS_SESSION_SQL)) {
			statement.setInt(1, classSessionId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<Attendance> attendances = new ArrayList<>();
				while (resultSet.next()) {
					attendances.add(mapRow(resultSet));
				}
				return attendances;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch attendance by class session", exception);
		}
	}

	@Override
	public List<Attendance> findByStudentId(int studentId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_STUDENT_SQL)) {
			statement.setInt(1, studentId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<Attendance> attendances = new ArrayList<>();
				while (resultSet.next()) {
					attendances.add(mapRow(resultSet));
				}
				return attendances;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch attendance by student", exception);
		}
	}

	private Attendance mapRow(ResultSet resultSet) throws SQLException {
		return new Attendance(
				resultSet.getInt("id"),
				resultSet.getInt("class_session_id"),
				resultSet.getInt("student_id"),
				AttendanceStatus.valueOf(resultSet.getString("status")));
	}
}