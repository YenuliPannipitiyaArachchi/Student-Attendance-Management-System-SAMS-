package com.sams.service;

import com.sams.dao.AttendanceDAO;
import com.sams.dao.AttendanceDAOImpl;
import com.sams.dao.ClassSessionDAO;
import com.sams.dao.ClassSessionDAOImpl;
import com.sams.dao.StudentDAO;
import com.sams.dao.StudentDAOImpl;
import com.sams.dao.SubjectDAO;
import com.sams.dao.SubjectDAOImpl;
import com.sams.model.Attendance;
import com.sams.model.AttendanceStatus;
import com.sams.model.ClassSession;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AttendanceServiceImpl implements AttendanceService {
	private final AttendanceDAO attendanceDAO;
	private final ClassSessionDAO classSessionDAO;
	private final StudentDAO studentDAO;
	private final SubjectDAO subjectDAO;

	public AttendanceServiceImpl() {
		this(new AttendanceDAOImpl(), new ClassSessionDAOImpl(), new StudentDAOImpl(), new SubjectDAOImpl());
	}

	public AttendanceServiceImpl(AttendanceDAO attendanceDAO,
			ClassSessionDAO classSessionDAO,
			StudentDAO studentDAO,
			SubjectDAO subjectDAO) {
		this.attendanceDAO = attendanceDAO;
		this.classSessionDAO = classSessionDAO;
		this.studentDAO = studentDAO;
		this.subjectDAO = subjectDAO;
	}

	@Override
	public int save(Attendance attendance) {
		validateAttendance(attendance, false);
		ensureClassSessionExists(attendance.getClassSessionId());
		ensureStudentExists(attendance.getStudentId());
		return attendanceDAO.save(attendance);
	}

	@Override
	public boolean update(Attendance attendance) {
		validateAttendance(attendance, true);
		ensureClassSessionExists(attendance.getClassSessionId());
		ensureStudentExists(attendance.getStudentId());
		return attendanceDAO.update(attendance);
	}

	@Override
	public boolean deleteById(int id) {
		return attendanceDAO.deleteById(id);
	}

	@Override
	public Optional<Attendance> findById(int id) {
		return attendanceDAO.findById(id);
	}

	@Override
	public List<Attendance> findAll() {
		return attendanceDAO.findAll();
	}

	@Override
	public List<Attendance> findByClassSessionId(int classSessionId) {
		return attendanceDAO.findByClassSessionId(classSessionId);
	}

	@Override
	public List<Attendance> findByStudentId(int studentId) {
		return attendanceDAO.findByStudentId(studentId);
	}

	@Override
	public boolean markAttendance(int classSessionId, int studentId, AttendanceStatus status) {
		if (status == null) {
			throw new IllegalArgumentException("Attendance status is required");
		}
		ensureClassSessionExists(classSessionId);
		ensureStudentExists(studentId);

		Optional<Attendance> existingAttendance = findByClassSessionId(classSessionId).stream()
				.filter(attendance -> attendance.getStudentId() == studentId)
				.findFirst();

		if (existingAttendance.isPresent()) {
			Attendance attendance = existingAttendance.get();
			attendance.setStatus(status);
			return update(attendance);
		}

		Attendance attendance = new Attendance(null, classSessionId, studentId, status);
		return save(attendance) > 0;
	}

	@Override
	public List<Attendance> findBySubjectId(int subjectId) {
		List<Attendance> report = new ArrayList<>();
		for (ClassSession classSession : classSessionDAO.findBySubjectId(subjectId)) {
			report.addAll(attendanceDAO.findByClassSessionId(classSession.getId()));
		}
		return deduplicate(report);
	}

	@Override
	public List<Attendance> findByCourseId(int courseId) {
		List<Attendance> report = new ArrayList<>();
		subjectDAO.findByCourseId(courseId)
				.forEach(subject -> report.addAll(findBySubjectId(subject.getId())));
		return deduplicate(report);
	}

	@Override
	public List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate) {
		validateDateRange(startDate, endDate);
		List<Attendance> report = new ArrayList<>();
		for (ClassSession classSession : classSessionDAO.findAll()) {
			LocalDate sessionDate = classSession.getDate();
			if (!sessionDate.isBefore(startDate) && !sessionDate.isAfter(endDate)) {
				report.addAll(attendanceDAO.findByClassSessionId(classSession.getId()));
			}
		}
		return deduplicate(report);
	}

	@Override
	public List<Attendance> findByStudentAndDateRange(int studentId, LocalDate startDate, LocalDate endDate) {
		validateDateRange(startDate, endDate);
		ensureStudentExists(studentId);
		List<Attendance> report = new ArrayList<>();
		for (Attendance attendance : findByStudentId(studentId)) {
			Optional<ClassSession> classSession = classSessionDAO.findById(attendance.getClassSessionId());
			if (classSession.isPresent()) {
				LocalDate sessionDate = classSession.get().getDate();
				if (!sessionDate.isBefore(startDate) && !sessionDate.isAfter(endDate)) {
					report.add(attendance);
				}
			}
		}
		return report;
	}

	private void validateAttendance(Attendance attendance, boolean requireId) {
		if (attendance == null) {
			throw new IllegalArgumentException("Attendance is required");
		}
		if (requireId && attendance.getId() == null) {
			throw new IllegalArgumentException("Attendance id is required");
		}
		if (attendance.getClassSessionId() == null) {
			throw new IllegalArgumentException("Class session id is required");
		}
		if (attendance.getStudentId() == null) {
			throw new IllegalArgumentException("Student id is required");
		}
		if (attendance.getStatus() == null) {
			throw new IllegalArgumentException("Attendance status is required");
		}
	}

	private void ensureClassSessionExists(Integer classSessionId) {
		if (classSessionId == null || classSessionDAO.findById(classSessionId).isEmpty()) {
			throw new IllegalArgumentException("Class session does not exist");
		}
	}

	private void ensureStudentExists(Integer studentId) {
		if (studentId == null || studentDAO.findById(studentId).isEmpty()) {
			throw new IllegalArgumentException("Student does not exist");
		}
	}

	private void validateDateRange(LocalDate startDate, LocalDate endDate) {
		if (startDate == null || endDate == null) {
			throw new IllegalArgumentException("Start date and end date are required");
		}
		if (startDate.isAfter(endDate)) {
			throw new IllegalArgumentException("Start date cannot be after end date");
		}
	}

	private List<Attendance> deduplicate(List<Attendance> attendances) {
		Map<Integer, Attendance> uniqueAttendances = new LinkedHashMap<>();
		for (Attendance attendance : attendances) {
			if (attendance.getId() != null) {
				uniqueAttendances.putIfAbsent(attendance.getId(), attendance);
			}
		}
		return new ArrayList<>(uniqueAttendances.values());
	}
}