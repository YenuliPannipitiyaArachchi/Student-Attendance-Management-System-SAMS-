package com.sams.dao;

import com.sams.model.LecturerSubject;
import com.sams.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LecturerSubjectDAOImpl implements LecturerSubjectDAO {
	private static final String INSERT_SQL = "INSERT INTO lecturer_subjects (lecturer_id, subject_id) VALUES (?, ?)";
	private static final String DELETE_SQL = "DELETE FROM lecturer_subjects WHERE lecturer_id = ? AND subject_id = ?";
	private static final String SELECT_BY_PAIR_SQL = "SELECT lecturer_id, subject_id FROM lecturer_subjects WHERE lecturer_id = ? AND subject_id = ?";
	private static final String SELECT_ALL_SQL = "SELECT lecturer_id, subject_id FROM lecturer_subjects ORDER BY lecturer_id, subject_id";
	private static final String SELECT_BY_LECTURER_SQL = "SELECT lecturer_id, subject_id FROM lecturer_subjects WHERE lecturer_id = ? ORDER BY subject_id";
	private static final String SELECT_BY_SUBJECT_SQL = "SELECT lecturer_id, subject_id FROM lecturer_subjects WHERE subject_id = ? ORDER BY lecturer_id";

	@Override
	public boolean save(LecturerSubject lecturerSubject) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
			statement.setInt(1, lecturerSubject.getLecturerId());
			statement.setInt(2, lecturerSubject.getSubjectId());
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to save lecturer-subject mapping", exception);
		}
	}

	@Override
	public boolean deleteByLecturerIdAndSubjectId(int lecturerId, int subjectId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {
			statement.setInt(1, lecturerId);
			statement.setInt(2, subjectId);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to delete lecturer-subject mapping", exception);
		}
	}

	@Override
	public Optional<LecturerSubject> findByLecturerIdAndSubjectId(int lecturerId, int subjectId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_PAIR_SQL)) {
			statement.setInt(1, lecturerId);
			statement.setInt(2, subjectId);
			try (ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(mapRow(resultSet));
				}
				return Optional.empty();
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to find lecturer-subject mapping", exception);
		}
	}

	@Override
	public List<LecturerSubject> findAll() {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
				ResultSet resultSet = statement.executeQuery()) {
			List<LecturerSubject> mappings = new ArrayList<>();
			while (resultSet.next()) {
				mappings.add(mapRow(resultSet));
			}
			return mappings;
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch lecturer-subject mappings", exception);
		}
	}

	@Override
	public List<LecturerSubject> findByLecturerId(int lecturerId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_LECTURER_SQL)) {
			statement.setInt(1, lecturerId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<LecturerSubject> mappings = new ArrayList<>();
				while (resultSet.next()) {
					mappings.add(mapRow(resultSet));
				}
				return mappings;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch mappings by lecturer", exception);
		}
	}

	@Override
	public List<LecturerSubject> findBySubjectId(int subjectId) {
		try (Connection connection = DBConnection.getInstance().getConnection();
				PreparedStatement statement = connection.prepareStatement(SELECT_BY_SUBJECT_SQL)) {
			statement.setInt(1, subjectId);
			try (ResultSet resultSet = statement.executeQuery()) {
				List<LecturerSubject> mappings = new ArrayList<>();
				while (resultSet.next()) {
					mappings.add(mapRow(resultSet));
				}
				return mappings;
			}
		} catch (SQLException exception) {
			throw new RuntimeException("Failed to fetch mappings by subject", exception);
		}
	}

	private LecturerSubject mapRow(ResultSet resultSet) throws SQLException {
		return new LecturerSubject(
				resultSet.getInt("lecturer_id"),
				resultSet.getInt("subject_id"));
	}
}
