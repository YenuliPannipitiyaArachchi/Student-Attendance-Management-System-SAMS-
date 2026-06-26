package com.sams.service;

import com.sams.model.Attendance;
import com.sams.model.AttendanceStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceService {
	int save(Attendance attendance);

	boolean update(Attendance attendance);

	boolean deleteById(int id);

	Optional<Attendance> findById(int id);

	List<Attendance> findAll();

	List<Attendance> findByClassSessionId(int classSessionId);

	List<Attendance> findByStudentId(int studentId);

	boolean markAttendance(int classSessionId, int studentId, AttendanceStatus status);

	List<Attendance> findBySubjectId(int subjectId);

	List<Attendance> findByCourseId(int courseId);

	List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate);

	List<Attendance> findByStudentAndDateRange(int studentId, LocalDate startDate, LocalDate endDate);
}
