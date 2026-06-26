package com.sams.service;

import com.sams.model.Course;

import java.util.List;
import java.util.Optional;

public interface CourseService {
	int save(Course course);

	boolean update(Course course);

	boolean deleteById(int id);

	Optional<Course> findById(int id);

	Optional<Course> findByName(String name);

	List<Course> findAll();
}
