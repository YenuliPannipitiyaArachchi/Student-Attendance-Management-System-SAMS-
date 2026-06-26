package com.sams.ui;

import com.sams.model.LecturerSubject;
import com.sams.service.LecturerSubjectService;
import com.sams.service.LecturerSubjectServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class LecturerSubjectController {
	@FXML
	private TextField lecturerIdField;

	@FXML
	private TextField subjectIdField;

	@FXML
	private TableView<LecturerSubject> lecturerSubjectTable;

	@FXML
	private Label messageLabel;

	private final LecturerSubjectService lecturerSubjectService;

	public LecturerSubjectController() {
		this(new LecturerSubjectServiceImpl());
	}

	public LecturerSubjectController(LecturerSubjectService lecturerSubjectService) {
		this.lecturerSubjectService = lecturerSubjectService;
	}

	@FXML
	private void initialize() {
		configureTable();
		refreshMappings();
		if (lecturerSubjectTable != null) {
			lecturerSubjectTable.getSelectionModel().selectedItemProperty().addListener(
					(observable, oldValue, selectedMapping) -> loadMappingToForm(selectedMapping));
		}
	}

	@FXML
	private void handleAssign(ActionEvent event) {
		int lecturerId = parseLecturerId();
		if (lecturerId < 0) {
			return;
		}
		int subjectId = parseSubjectId();
		if (subjectId < 0) {
			return;
		}
		boolean assigned = lecturerSubjectService.assignLecturerToSubject(lecturerId, subjectId);
		showInfo(assigned ? "Lecturer assigned to subject" : "Assignment failed");
		refreshMappings();
	}

	@FXML
	private void handleRemove(ActionEvent event) {
		int lecturerId = parseLecturerId();
		if (lecturerId < 0) {
			return;
		}
		int subjectId = parseSubjectId();
		if (subjectId < 0) {
			return;
		}
		boolean removed = lecturerSubjectService.removeLecturerFromSubject(lecturerId, subjectId);
		showInfo(removed ? "Assignment removed" : "Removal failed");
		refreshMappings();
	}

	public ObservableList<LecturerSubject> getMappings() {
		return FXCollections.observableArrayList(lecturerSubjectService.findAll());
	}

	private int parseLecturerId() {
		try {
			return Integer.parseInt(lecturerIdField.getText().trim());
		} catch (RuntimeException ex) {
			showError("Lecturer id must be a number");
			return -1;
		}
	}

	private int parseSubjectId() {
		try {
			return Integer.parseInt(subjectIdField.getText().trim());
		} catch (RuntimeException ex) {
			showError("Subject id must be a number");
			return -1;
		}
	}

	private void refreshMappings() {
		if (lecturerSubjectTable != null) {
			lecturerSubjectTable.setItems(FXCollections.observableArrayList(lecturerSubjectService.findAll()));
		}
	}

	private void loadMappingToForm(LecturerSubject mapping) {
		if (mapping == null) {
			return;
		}
		lecturerIdField.setText(mapping.getLecturerId() != null ? mapping.getLecturerId().toString() : "");
		subjectIdField.setText(mapping.getSubjectId() != null ? mapping.getSubjectId().toString() : "");
	}

	private void configureTable() {
		if (lecturerSubjectTable == null) {
			return;
		}
		TableColumn<LecturerSubject, Integer> lecturerIdColumn = new TableColumn<>("Lecturer ID");
		lecturerIdColumn.setCellValueFactory(new PropertyValueFactory<>("lecturerId"));

		TableColumn<LecturerSubject, Integer> subjectIdColumn = new TableColumn<>("Subject ID");
		subjectIdColumn.setCellValueFactory(new PropertyValueFactory<>("subjectId"));

		lecturerSubjectTable.getColumns().setAll(lecturerIdColumn, subjectIdColumn);
		lecturerSubjectTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void showInfo(String message) {
		if (messageLabel != null) {
			messageLabel.setStyle("-fx-text-fill: #1b5e20;");
			messageLabel.setText(message);
		}
	}

	private void showError(String message) {
		if (messageLabel != null) {
			messageLabel.setStyle("-fx-text-fill: #b71c1c;");
			messageLabel.setText(message);
		}
	}
}
