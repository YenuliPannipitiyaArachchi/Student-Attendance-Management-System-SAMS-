package com.sams.service;

import com.sams.dao.LecturerDAO;
import com.sams.dao.LecturerDAOImpl;
import com.sams.model.Lecturer;

import java.util.List;
import java.util.Optional;

public class LecturerServiceImpl implements LecturerService {
	private final LecturerDAO lecturerDAO;

	public LecturerServiceImpl() {
		this(new LecturerDAOImpl());
	}

	public LecturerServiceImpl(LecturerDAO lecturerDAO) {
		this.lecturerDAO = lecturerDAO;
	}

	@Override
	public int save(Lecturer lecturer) {
		validateLecturer(lecturer, false);
		return lecturerDAO.save(lecturer);
	}

	@Override
	public boolean update(Lecturer lecturer) {
		validateLecturer(lecturer, true);
		return lecturerDAO.update(lecturer);
	}

	@Override
	public boolean deleteById(int id) {
		return lecturerDAO.deleteById(id);
	}

	@Override
	public Optional<Lecturer> findById(int id) {
		return lecturerDAO.findById(id);
	}

	@Override
	public Optional<Lecturer> findByEmail(String email) {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		return lecturerDAO.findByEmail(email.trim());
	}

	@Override
	public List<Lecturer> findAll() {
		return lecturerDAO.findAll();
	}

	private void validateLecturer(Lecturer lecturer, boolean requireId) {
		if (lecturer == null) {
			throw new IllegalArgumentException("Lecturer is required");
		}
		if (requireId && lecturer.getId() == null) {
			throw new IllegalArgumentException("Lecturer id is required");
		}
		if (lecturer.getName() == null || lecturer.getName().isBlank()) {
			throw new IllegalArgumentException("Lecturer name is required");
		}
		if (lecturer.getEmail() == null || lecturer.getEmail().isBlank()) {
			throw new IllegalArgumentException("Lecturer email is required");
		}
	}
}
