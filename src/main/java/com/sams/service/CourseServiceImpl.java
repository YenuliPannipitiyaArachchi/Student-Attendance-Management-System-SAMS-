package com.sams.service;

import com.sams.dao.CourseDAO;
import com.sams.dao.CourseDAOImpl;
import com.sams.model.Course;

import java.util.List;
import java.util.Optional;

public class CourseServiceImpl implements CourseService {
	private final CourseDAO courseDAO;

	public CourseServiceImpl() {
		this(new CourseDAOImpl());
	}

	public CourseServiceImpl(CourseDAO courseDAO) {
		this.courseDAO = courseDAO;
	}

	@Override
	public int save(Course course) {
		validateCourse(course, false);
		return courseDAO.save(course);
	}

	@Override
	public boolean update(Course course) {
		validateCourse(course, true);
		return courseDAO.update(course);
	}

	@Override
	public boolean deleteById(int id) {
		return courseDAO.deleteById(id);
	}

	@Override
	public Optional<Course> findById(int id) {
		return courseDAO.findById(id);
	}

	@Override
	public Optional<Course> findByName(String name) {
		if (name == null || name.isBlank()) {
			return Optional.empty();
		}
		return courseDAO.findByName(name.trim());
	}

	@Override
	public List<Course> findAll() {
		return courseDAO.findAll();
	}

	private void validateCourse(Course course, boolean requireId) {
		if (course == null) {
			throw new IllegalArgumentException("Course is required");
		}
		if (requireId && course.getId() == null) {
			throw new IllegalArgumentException("Course id is required");
		}
		if (course.getName() == null || course.getName().isBlank()) {
			throw new IllegalArgumentException("Course name is required");
		}
	}
}
