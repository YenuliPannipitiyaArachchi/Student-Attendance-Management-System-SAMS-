package com.sams.service;

import com.sams.dao.ClassSessionDAO;
import com.sams.dao.ClassSessionDAOImpl;
import com.sams.dao.LecturerDAO;
import com.sams.dao.LecturerDAOImpl;
import com.sams.dao.SubjectDAO;
import com.sams.dao.SubjectDAOImpl;
import com.sams.model.ClassSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ClassSessionServiceImpl implements ClassSessionService {
	private final ClassSessionDAO classSessionDAO;
	private final SubjectDAO subjectDAO;
	private final LecturerDAO lecturerDAO;

	public ClassSessionServiceImpl() {
		this(new ClassSessionDAOImpl(), new SubjectDAOImpl(), new LecturerDAOImpl());
	}

	public ClassSessionServiceImpl(ClassSessionDAO classSessionDAO, SubjectDAO subjectDAO, LecturerDAO lecturerDAO) {
		this.classSessionDAO = classSessionDAO;
		this.subjectDAO = subjectDAO;
		this.lecturerDAO = lecturerDAO;
	}

	@Override
	public int save(ClassSession classSession) {
		validateClassSession(classSession, false);
		ensureSubjectExists(classSession.getSubjectId());
		ensureLecturerExists(classSession.getLecturerId());
		return classSessionDAO.save(classSession);
	}

	@Override
	public boolean update(ClassSession classSession) {
		validateClassSession(classSession, true);
		ensureSubjectExists(classSession.getSubjectId());
		ensureLecturerExists(classSession.getLecturerId());
		return classSessionDAO.update(classSession);
	}

	@Override
	public boolean deleteById(int id) {
		return classSessionDAO.deleteById(id);
	}

	@Override
	public Optional<ClassSession> findById(int id) {
		return classSessionDAO.findById(id);
	}

	@Override
	public List<ClassSession> findAll() {
		return classSessionDAO.findAll();
	}

	@Override
	public List<ClassSession> findBySubjectId(int subjectId) {
		return classSessionDAO.findBySubjectId(subjectId);
	}

	@Override
	public List<ClassSession> findByLecturerId(int lecturerId) {
		return classSessionDAO.findByLecturerId(lecturerId);
	}

	@Override
	public List<ClassSession> findByDate(LocalDate date) {
		return classSessionDAO.findByDate(date);
	}

	private void validateClassSession(ClassSession classSession, boolean requireId) {
		if (classSession == null) {
			throw new IllegalArgumentException("Class session is required");
		}
		if (requireId && classSession.getId() == null) {
			throw new IllegalArgumentException("Class session id is required");
		}
		if (classSession.getSubjectId() == null) {
			throw new IllegalArgumentException("Subject id is required");
		}
		if (classSession.getLecturerId() == null) {
			throw new IllegalArgumentException("Lecturer id is required");
		}
		if (classSession.getDate() == null) {
			throw new IllegalArgumentException("Date is required");
		}
		if (classSession.getTimeSlot() == null || classSession.getTimeSlot().isBlank()) {
			throw new IllegalArgumentException("Time slot is required");
		}
	}

	private void ensureSubjectExists(Integer subjectId) {
		if (subjectId == null || subjectDAO.findById(subjectId).isEmpty()) {
			throw new IllegalArgumentException("Subject does not exist");
		}
	}

	private void ensureLecturerExists(Integer lecturerId) {
		if (lecturerId == null || lecturerDAO.findById(lecturerId).isEmpty()) {
			throw new IllegalArgumentException("Lecturer does not exist");
		}
	}
}
