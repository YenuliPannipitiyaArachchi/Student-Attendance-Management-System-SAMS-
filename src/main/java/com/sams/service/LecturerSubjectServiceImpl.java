package com.sams.service;

import com.sams.dao.LecturerSubjectDAO;
import com.sams.dao.LecturerSubjectDAOImpl;
import com.sams.model.LecturerSubject;

import java.util.List;
import java.util.Optional;

public class LecturerSubjectServiceImpl implements LecturerSubjectService {
	private final LecturerSubjectDAO lecturerSubjectDAO;

	public LecturerSubjectServiceImpl() {
		this(new LecturerSubjectDAOImpl());
	}

	public LecturerSubjectServiceImpl(LecturerSubjectDAO lecturerSubjectDAO) {
		this.lecturerSubjectDAO = lecturerSubjectDAO;
	}

	@Override
	public boolean assignLecturerToSubject(int lecturerId, int subjectId) {
		return lecturerSubjectDAO.save(new LecturerSubject(lecturerId, subjectId));
	}

	@Override
	public boolean removeLecturerFromSubject(int lecturerId, int subjectId) {
		return lecturerSubjectDAO.deleteByLecturerIdAndSubjectId(lecturerId, subjectId);
	}

	@Override
	public Optional<LecturerSubject> findByLecturerIdAndSubjectId(int lecturerId, int subjectId) {
		return lecturerSubjectDAO.findByLecturerIdAndSubjectId(lecturerId, subjectId);
	}

	@Override
	public List<LecturerSubject> findAll() {
		return lecturerSubjectDAO.findAll();
	}

	@Override
	public List<LecturerSubject> findByLecturerId(int lecturerId) {
		return lecturerSubjectDAO.findByLecturerId(lecturerId);
	}

	@Override
	public List<LecturerSubject> findBySubjectId(int subjectId) {
		return lecturerSubjectDAO.findBySubjectId(subjectId);
	}
}
