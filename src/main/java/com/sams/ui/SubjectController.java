package com.sams.ui;

import com.sams.model.Subject;
import com.sams.service.SubjectService;
import com.sams.service.SubjectServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class SubjectController {
	@FXML
	private TextField idField;

	@FXML
	private TextField nameField;

	@FXML
	private TextField courseIdField;

	@FXML
	private ComboBox<Integer> courseIdComboBox;

	@FXML
	private TableView<Subject> subjectTable;

	@FXML
	private Label messageLabel;

	private final SubjectService subjectService;

	public SubjectController() {
		this(new SubjectServiceImpl());
	}

	public SubjectController(SubjectService subjectService) {
		this.subjectService = subjectService;
	}

	@FXML
	private void initialize() {
		configureTable();
		refreshSubjects();
		if (subjectTable != null) {
			subjectTable.getSelectionModel().selectedItemProperty()
					.addListener((observable, oldValue, selectedSubject) -> loadSubjectToForm(selectedSubject));
		}
	}

	@FXML
	private void handleSave(ActionEvent event) {
		Subject subject = readSubjectForm(false);
		if (subject == null) {
			return;
		}
		int id = subjectService.save(subject);
		showInfo("Subject saved with id " + id);
		refreshSubjects();
		clearForm();
	}

	@FXML
	private void handleUpdate(ActionEvent event) {
		Subject subject = readSubjectForm(true);
		if (subject == null) {
			return;
		}
		boolean updated = subjectService.update(subject);
		showInfo(updated ? "Subject updated" : "Subject not updated");
		refreshSubjects();
	}

	@FXML
	private void handleDelete(ActionEvent event) {
		Integer id = parseId();
		if (id == null) {
			showError("Subject id is required");
			return;
		}
		boolean deleted = subjectService.deleteById(id);
		showInfo(deleted ? "Subject deleted" : "Subject not deleted");
		refreshSubjects();
		clearForm();
	}

	public ObservableList<Subject> getSubjects() {
		return FXCollections.observableArrayList(subjectService.findAll());
	}

	public void loadSubjectToForm(Subject subject) {
		if (subject == null) {
			return;
		}
		idField.setText(subject.getId() != null ? subject.getId().toString() : "");
		nameField.setText(subject.getName());
		Integer courseId = subject.getCourseId();
		courseIdField.setText(courseId != null ? courseId.toString() : "");
		if (courseIdComboBox != null) {
			courseIdComboBox.setValue(courseId);
		}
	}

	private Subject readSubjectForm(boolean requireId) {
		Integer id = parseId();
		if (requireId && id == null) {
			showError("Subject id is required");
			return null;
		}
		Integer courseId = parseCourseId();
		if (courseIdField.getText() != null && !courseIdField.getText().isBlank() && courseId == null) {
			return null;
		}
		Subject subject = new Subject();
		subject.setId(id);
		subject.setName(nameField.getText());
		subject.setCourseId(courseId);
		return subject;
	}

	private Integer parseId() {
		String text = idField.getText();
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError("Subject id must be a number");
			return null;
		}
	}

	private Integer parseCourseId() {
		if (courseIdComboBox != null && courseIdComboBox.getValue() != null) {
			return courseIdComboBox.getValue();
		}
		String text = courseIdField.getText();
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError("Course id must be a number");
			return null;
		}
	}

	private void refreshSubjects() {
		if (subjectTable != null) {
			subjectTable.setItems(FXCollections.observableArrayList(subjectService.findAll()));
		}
	}

	private void configureTable() {
		if (subjectTable == null) {
			return;
		}
		TableColumn<Subject, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Subject, String> nameColumn = new TableColumn<>("Name");
		nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

		TableColumn<Subject, Integer> courseIdColumn = new TableColumn<>("Course ID");
		courseIdColumn.setCellValueFactory(new PropertyValueFactory<>("courseId"));

		subjectTable.getColumns().setAll(idColumn, nameColumn, courseIdColumn);
		subjectTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void clearForm() {
		idField.clear();
		nameField.clear();
		courseIdField.clear();
		if (courseIdComboBox != null) {
			courseIdComboBox.setValue(null);
		}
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
