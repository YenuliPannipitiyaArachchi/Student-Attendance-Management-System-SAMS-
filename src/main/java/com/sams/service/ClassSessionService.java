package com.sams.service;

import com.sams.model.ClassSession;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ClassSessionService {
	int save(ClassSession classSession);

	boolean update(ClassSession classSession);

	boolean deleteById(int id);

	Optional<ClassSession> findById(int id);

	List<ClassSession> findAll();

	List<ClassSession> findBySubjectId(int subjectId);

	List<ClassSession> findByLecturerId(int lecturerId);

	List<ClassSession> findByDate(LocalDate date);
}
