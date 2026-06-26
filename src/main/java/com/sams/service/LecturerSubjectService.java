package com.sams.service;

import com.sams.model.LecturerSubject;

import java.util.List;
import java.util.Optional;

public interface LecturerSubjectService {
	boolean assignLecturerToSubject(int lecturerId, int subjectId);

	boolean removeLecturerFromSubject(int lecturerId, int subjectId);

	Optional<LecturerSubject> findByLecturerIdAndSubjectId(int lecturerId, int subjectId);

	List<LecturerSubject> findAll();

	List<LecturerSubject> findByLecturerId(int lecturerId);

	List<LecturerSubject> findBySubjectId(int subjectId);
}
