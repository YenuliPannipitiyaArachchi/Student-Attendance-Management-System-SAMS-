package com.sams.service;

import com.sams.model.Student;

import java.util.List;
import java.util.Optional;

public interface StudentService {
	int save(Student student);

	boolean update(Student student);

	boolean deleteById(int id);

	Optional<Student> findById(int id);

	Optional<Student> findByRegNumber(String regNumber);

	List<Student> findAll();

	List<Student> findByCourseId(int courseId);
}
