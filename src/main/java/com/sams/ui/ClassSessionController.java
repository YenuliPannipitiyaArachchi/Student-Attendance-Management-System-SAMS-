package com.sams.ui;

import com.sams.model.ClassSession;
import com.sams.service.ClassSessionService;
import com.sams.service.ClassSessionServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class ClassSessionController {
	@FXML
	private TextField idField;

	@FXML
	private TextField subjectIdField;

	@FXML
	private TextField lecturerIdField;

	@FXML
	private DatePicker datePicker;

	@FXML
	private TextField timeSlotField;

	@FXML
	private TableView<ClassSession> classSessionTable;

	@FXML
	private Label messageLabel;

	private final ClassSessionService classSessionService;

	public ClassSessionController() {
		this(new ClassSessionServiceImpl());
	}

	public ClassSessionController(ClassSessionService classSessionService) {
		this.classSessionService = classSessionService;
	}

	@FXML
	private void initialize() {
		configureTable();
		refreshSessions();
		if (classSessionTable != null) {
			classSessionTable.getSelectionModel().selectedItemProperty()
					.addListener((observable, oldValue, selectedSession) -> loadSessionToForm(selectedSession));
		}
	}

	@FXML
	private void handleSave(ActionEvent event) {
		ClassSession classSession = readSessionForm(false);
		if (classSession == null) {
			return;
		}
		int id = classSessionService.save(classSession);
		showInfo("Class session saved with id " + id);
		refreshSessions();
		clearForm();
	}

	@FXML
	private void handleUpdate(ActionEvent event) {
		ClassSession classSession = readSessionForm(true);
		if (classSession == null) {
			return;
		}
		boolean updated = classSessionService.update(classSession);
		showInfo(updated ? "Class session updated" : "Class session not updated");
		refreshSessions();
	}

	@FXML
	private void handleDelete(ActionEvent event) {
		Integer id = parseId();
		if (id == null) {
			showError("Class session id is required");
			return;
		}
		boolean deleted = classSessionService.deleteById(id);
		showInfo(deleted ? "Class session deleted" : "Class session not deleted");
		refreshSessions();
		clearForm();
	}

	public ObservableList<ClassSession> getClassSessions() {
		return FXCollections.observableArrayList(classSessionService.findAll());
	}

	public void loadSessionToForm(ClassSession classSession) {
		if (classSession == null) {
			return;
		}
		idField.setText(classSession.getId() != null ? classSession.getId().toString() : "");
		subjectIdField.setText(classSession.getSubjectId() != null ? classSession.getSubjectId().toString() : "");
		lecturerIdField.setText(classSession.getLecturerId() != null ? classSession.getLecturerId().toString() : "");
		datePicker.setValue(classSession.getDate());
		timeSlotField.setText(classSession.getTimeSlot());
	}

	public ObservableList<ClassSession> getSessionsByDate(LocalDate date) {
		return FXCollections.observableArrayList(classSessionService.findByDate(date));
	}

	private ClassSession readSessionForm(boolean requireId) {
		Integer id = parseId();
		if (requireId && id == null) {
			showError("Class session id is required");
			return null;
		}
		Integer subjectId = parseRequiredField(subjectIdField, "Subject id");
		if (subjectId == null) {
			return null;
		}
		Integer lecturerId = parseRequiredField(lecturerIdField, "Lecturer id");
		if (lecturerId == null) {
			return null;
		}
		if (datePicker.getValue() == null) {
			showError("Date is required");
			return null;
		}
		if (timeSlotField.getText() == null || timeSlotField.getText().isBlank()) {
			showError("Time slot is required");
			return null;
		}
		ClassSession classSession = new ClassSession();
		classSession.setId(id);
		classSession.setSubjectId(subjectId);
		classSession.setLecturerId(lecturerId);
		classSession.setDate(datePicker.getValue());
		classSession.setTimeSlot(timeSlotField.getText());
		return classSession;
	}

	private Integer parseId() {
		String text = idField.getText();
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError("Class session id must be a number");
			return null;
		}
	}

	private Integer parseRequiredField(TextField field, String fieldName) {
		String text = field.getText();
		if (text == null || text.isBlank()) {
			showError(fieldName + " is required");
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError(fieldName + " must be a number");
			return null;
		}
	}

	private void refreshSessions() {
		if (classSessionTable != null) {
			classSessionTable.setItems(FXCollections.observableArrayList(classSessionService.findAll()));
		}
	}

	private void configureTable() {
		if (classSessionTable == null) {
			return;
		}
		TableColumn<ClassSession, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<ClassSession, Integer> subjectIdColumn = new TableColumn<>("Subject ID");
		subjectIdColumn.setCellValueFactory(new PropertyValueFactory<>("subjectId"));

		TableColumn<ClassSession, Integer> lecturerIdColumn = new TableColumn<>("Lecturer ID");
		lecturerIdColumn.setCellValueFactory(new PropertyValueFactory<>("lecturerId"));

		TableColumn<ClassSession, LocalDate> dateColumn = new TableColumn<>("Date");
		dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

		TableColumn<ClassSession, String> timeSlotColumn = new TableColumn<>("Time Slot");
		timeSlotColumn.setCellValueFactory(new PropertyValueFactory<>("timeSlot"));

		classSessionTable.getColumns().setAll(idColumn, subjectIdColumn, lecturerIdColumn, dateColumn, timeSlotColumn);
		classSessionTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void clearForm() {
		idField.clear();
		subjectIdField.clear();
		lecturerIdField.clear();
		if (datePicker != null) {
			datePicker.setValue(null);
		}
		timeSlotField.clear();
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
