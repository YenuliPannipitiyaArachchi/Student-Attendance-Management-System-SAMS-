package com.sams.dao;

import com.sams.model.ClassSession;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClassSessionDAOImpl implements ClassSessionDAO {
	private static final String INSERT_SQL = "INSERT INTO class_sessions (subject_id, lecturer_id, `date`, time_slot) VALUES (?, ?, ?, ?)";
	private static final String UPDATE_SQL = "UPDATE class_sessions SET subject_id = ?, lecturer_id = ?, `date` = ?, time_slot = ? WHERE id = ?";
	private static final String DELETE_SQL = "DELETE FROM class_sessions WHERE id = ?";
	private static final String SELECT_BY_ID_SQL = "SELECT id, subject_id, lecturer_id, `date`, time_slot FROM class_sessions WHERE id = ?";
	private static final String SELECT_ALL_SQL = "SELECT id, subject_id, lecturer_id, `date`, time_slot FROM class_sessions ORDER BY id";
	private static final String SELECT_BY_SUBJECT_SQL = "SELECT id, subject_id, lecturer_id, `date`, time_slot FROM class_sessions WHERE subject_id = ? ORDER BY `date`, time_slot";
	private static final String SELECT_BY_LECTURER_SQL = "SELECT id, subject_id, lecturer_id, `date`, time_slot FROM class_sessions WHERE lecturer_id = ? ORDER BY `date`, time_slot";
	private static final String SELECT_BY_DATE_SQL = "SELECT id, subject_id, lecturer_id, `date`, time_slot FROM class_sessions WHERE `date` = ? ORDER BY time_slot";

	@Override
	public int save(ClassSession classSession) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL,
						Statement.RETURN_GENERATED_KEYS)) {
			statement.setInt(1, classSession.getSubjectId());
			statement.setInt(2, classSession.getLecturerId());
			statement.setDate(3, Date.valueOf(classSession.getDate()));
			statement.setString(4, classSession.getTimeSlot());
			statement.executeUpdate();

			try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
				if (generatedKeys.next()) {
					int id = generatedKeys.getInt(1);
					classSession.setId(id);
					return id;
				}
			}
			return 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save class session", exception);
		}
	}

	@Override
	public boolean update(ClassSession classSession) {
		if (classSession.getId() == null) {
			return false;
		}
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
			statement.setInt(1, classSession.getSubjectId());
			statement.setInt(2, classSession.getLecturerId());
			statement.setDate(3, Date.valueOf(classSession.getDate()));
			statement.setString(4, classSession.getTimeSlot());
			statement.setInt(5, classSession.getId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to update class session", exception);
		}
	}

	@Override
	public boolean deleteById(int id) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, id);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete class session", exception);
		}
	}

	@Override
	public Optional<ClassSession> findById(int id) {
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
			throw new RuntimeException("Failed to find class session by id", exception);
		}
	}

	@Override
	public List<ClassSession> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<ClassSession> classSessions = new ArrayList<>();
			while (resultSet.next()) {
				classSessions.add(mapRow(resultSet));
			}
			return classSessions;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch class sessions", exception);
		}
	}

	@Override
	public List<ClassSession> findBySubjectId(int subjectId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_SUBJECT_SQL)) {
			statement.setInt(1, subjectId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<ClassSession> classSessions = new ArrayList<>();
				while (resultSet.next()) {
					classSessions.add(mapRow(resultSet));
				}
				return classSessions;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch class sessions by subject", exception);
		}
	}

	@Override
	public List<ClassSession> findByLecturerId(int lecturerId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_LECTURER_SQL)) {
			statement.setInt(1, lecturerId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<ClassSession> classSessions = new ArrayList<>();
				while (resultSet.next()) {
					classSessions.add(mapRow(resultSet));
				}
				return classSessions;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch class sessions by lecturer", exception);
		}
	}

	@Override
	public List<ClassSession> findByDate(LocalDate date) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_DATE_SQL)) {
			statement.setDate(1, Date.valueOf(date));
			try (ResultSet resultSet = statement.executeQuery()) {
				List<ClassSession> classSessions = new ArrayList<>();
				while (resultSet.next()) {
					classSessions.add(mapRow(resultSet));
				}
				return classSessions;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch class sessions by date", exception);
		}
	}

	private ClassSession mapRow(ResultSet resultSet) throws SQLException {
		return new ClassSession(
				resultSet.getInt("id"),
				resultSet.getInt("subject_id"),
				resultSet.getInt("lecturer_id"),
				resultSet.getDate("date").toLocalDate(),
				resultSet.getString("time_slot"));
	}
}
