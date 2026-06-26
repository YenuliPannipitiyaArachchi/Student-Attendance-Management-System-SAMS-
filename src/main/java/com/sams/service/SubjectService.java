package com.sams.service;

import com.sams.model.Subject;

import java.util.List;
import java.util.Optional;

public interface SubjectService {
	int save(Subject subject);

	boolean update(Subject subject);

	boolean deleteById(int id);

	Optional<Subject> findById(int id);

	Optional<Subject> findByNameAndCourseId(String name, int courseId);

	List<Subject> findAll();

	List<Subject> findByCourseId(int courseId);
}
