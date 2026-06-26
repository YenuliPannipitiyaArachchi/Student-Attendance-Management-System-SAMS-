package com.sams.service;

import com.sams.dao.CourseDAO;
import com.sams.dao.CourseDAOImpl;
import com.sams.dao.SubjectDAO;
import com.sams.dao.SubjectDAOImpl;
import com.sams.model.Subject;

import java.util.List;
import java.util.Optional;

public class SubjectServiceImpl implements SubjectService {
	private final SubjectDAO subjectDAO;
	private final CourseDAO courseDAO;

	public SubjectServiceImpl() {
		this(new SubjectDAOImpl(), new CourseDAOImpl());
	}

	public SubjectServiceImpl(SubjectDAO subjectDAO, CourseDAO courseDAO) {
		this.subjectDAO = subjectDAO;
		this.courseDAO = courseDAO;
	}

	@Override
	public int save(Subject subject) {
		validateSubject(subject, false);
		ensureCourseExists(subject.getCourseId());
		return subjectDAO.save(subject);
	}

	@Override
	public boolean update(Subject subject) {
		validateSubject(subject, true);
		ensureCourseExists(subject.getCourseId());
		return subjectDAO.update(subject);
	}

	@Override
	public boolean deleteById(int id) {
		return subjectDAO.deleteById(id);
	}

	@Override
	public Optional<Subject> findById(int id) {
		return subjectDAO.findById(id);
	}

	@Override
	public Optional<Subject> findByNameAndCourseId(String name, int courseId) {
		if (name == null || name.isBlank()) {
			return Optional.empty();
		}
		return subjectDAO.findByNameAndCourseId(name.trim(), courseId);
	}

	@Override
	public List<Subject> findAll() {
		return subjectDAO.findAll();
	}

	@Override
	public List<Subject> findByCourseId(int courseId) {
		return subjectDAO.findByCourseId(courseId);
	}

	private void validateSubject(Subject subject, boolean requireId) {
		if (subject == null) {
			throw new IllegalArgumentException("Subject is required");
		}
		if (requireId && subject.getId() == null) {
			throw new IllegalArgumentException("Subject id is required");
		}
		if (subject.getName() == null || subject.getName().isBlank()) {
			throw new IllegalArgumentException("Subject name is required");
		}
		if (subject.getCourseId() == null) {
			throw new IllegalArgumentException("Course id is required for subject");
		}
	}

	private void ensureCourseExists(Integer courseId) {
		if (courseId == null || courseDAO.findById(courseId).isEmpty()) {
			throw new IllegalArgumentException("Course does not exist");
		}
	}
}
