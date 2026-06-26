package com.sams.service;

import com.sams.model.Lecturer;

import java.util.List;
import java.util.Optional;

public interface LecturerService {
	int save(Lecturer lecturer);

	boolean update(Lecturer lecturer);

	boolean deleteById(int id);

	Optional<Lecturer> findById(int id);

	Optional<Lecturer> findByEmail(String email);

	List<Lecturer> findAll();
}
