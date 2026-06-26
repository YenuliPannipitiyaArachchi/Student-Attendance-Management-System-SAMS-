package com.sams.dao;

import com.sams.model.Attendance;

import java.util.List;
import java.util.Optional;

public interface AttendanceDAO {
	int save(Attendance attendance);

	boolean update(Attendance attendance);

	boolean deleteById(int id);

	Optional<Attendance> findById(int id);

	List<Attendance> findAll();

	List<Attendance> findByClassSessionId(int classSessionId);

	List<Attendance> findByStudentId(int studentId);
}
