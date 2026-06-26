package com.sams.service;

import com.sams.dao.CourseDAO;
import com.sams.dao.CourseDAOImpl;
import com.sams.dao.StudentDAO;
import com.sams.dao.StudentDAOImpl;
import com.sams.model.Student;

import java.util.List;
import java.util.Optional;

public class StudentServiceImpl implements StudentService {
	private final StudentDAO studentDAO;
	private final CourseDAO courseDAO;

	public StudentServiceImpl() {
		this(new StudentDAOImpl(), new CourseDAOImpl());
	}

	public StudentServiceImpl(StudentDAO studentDAO, CourseDAO courseDAO) {
		this.studentDAO = studentDAO;
		this.courseDAO = courseDAO;
	}

	@Override
	public int save(Student student) {
		validateStudent(student, false);
		ensureCourseExists(student.getCourseId());
		return studentDAO.save(student);
	}

	@Override
	public boolean update(Student student) {
		validateStudent(student, true);
		ensureCourseExists(student.getCourseId());
		return studentDAO.update(student);
	}

	@Override
	public boolean deleteById(int id) {
		return studentDAO.deleteById(id);
	}

	@Override
	public Optional<Student> findById(int id) {
		return studentDAO.findById(id);
	}

	@Override
	public Optional<Student> findByRegNumber(String regNumber) {
		if (regNumber == null || regNumber.isBlank()) {
			return Optional.empty();
		}
		return studentDAO.findByRegNumber(regNumber.trim());
	}

	@Override
	public List<Student> findAll() {
		return studentDAO.findAll();
	}

	@Override
	public List<Student> findByCourseId(int courseId) {
		return studentDAO.findByCourseId(courseId);
	}

	private void validateStudent(Student student, boolean requireId) {
		if (student == null) {
			throw new IllegalArgumentException("Student is required");
		}
		if (requireId && student.getId() == null) {
			throw new IllegalArgumentException("Student id is required");
		}
		if (student.getName() == null || student.getName().isBlank()) {
			throw new IllegalArgumentException("Student name is required");
		}
		if (student.getRegNumber() == null || student.getRegNumber().isBlank()) {
			throw new IllegalArgumentException("Registration number is required");
		}
		if (student.getCourseId() == null) {
			throw new IllegalArgumentException("Course id is required for student");
		}
	}

	private void ensureCourseExists(Integer courseId) {
		if (courseId == null || courseDAO.findById(courseId).isEmpty()) {
			throw new IllegalArgumentException("Course does not exist");
		}
	}
}
