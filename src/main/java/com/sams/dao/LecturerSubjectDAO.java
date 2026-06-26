package com.sams.dao;

import com.sams.model.LecturerSubject;

import java.util.List;
import java.util.Optional;

public interface LecturerSubjectDAO {
	boolean save(LecturerSubject lecturerSubject);

	boolean deleteByLecturerIdAndSubjectId(int lecturerId, int subjectId);

	Optional<LecturerSubject> findByLecturerIdAndSubjectId(int lecturerId, int subjectId);

	List<LecturerSubject> findAll();

	List<LecturerSubject> findByLecturerId(int lecturerId);

	List<LecturerSubject> findBySubjectId(int subjectId);
}
