package com.sams.ui;

import com.sams.model.Lecturer;
import com.sams.service.LecturerService;
import com.sams.service.LecturerServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class LecturerController {
	@FXML
	private TextField idField;

	@FXML
	private TextField nameField;

	@FXML
	private TextField emailField;

	@FXML
	private TextField phoneField;

	@FXML
	private TableView<Lecturer> lecturerTable;

	@FXML
	private Label messageLabel;

	private final LecturerService lecturerService;

	public LecturerController() {
		this(new LecturerServiceImpl());
	}

	public LecturerController(LecturerService lecturerService) {
		this.lecturerService = lecturerService;
	}

	@FXML
	private void initialize() {
		configureTable();
		refreshLecturers();
		if (lecturerTable != null) {
			lecturerTable.getSelectionModel().selectedItemProperty()
					.addListener((observable, oldValue, selectedLecturer) -> loadLecturerToForm(selectedLecturer));
		}
	}

	@FXML
	private void handleSave(ActionEvent event) {
		Lecturer lecturer = readLecturerForm(false);
		if (lecturer == null) {
			return;
		}
		int id = lecturerService.save(lecturer);
		showInfo("Lecturer saved with id " + id);
		refreshLecturers();
		clearForm();
	}

	@FXML
	private void handleUpdate(ActionEvent event) {
		Lecturer lecturer = readLecturerForm(true);
		if (lecturer == null) {
			return;
		}
		boolean updated = lecturerService.update(lecturer);
		showInfo(updated ? "Lecturer updated" : "Lecturer not updated");
		refreshLecturers();
	}

	@FXML
	private void handleDelete(ActionEvent event) {
		Integer id = parseId();
		if (id == null) {
			showError("Lecturer id is required");
			return;
		}
		boolean deleted = lecturerService.deleteById(id);
		showInfo(deleted ? "Lecturer deleted" : "Lecturer not deleted");
		refreshLecturers();
		clearForm();
	}

	public ObservableList<Lecturer> getLecturers() {
		return FXCollections.observableArrayList(lecturerService.findAll());
	}

	public void loadLecturerToForm(Lecturer lecturer) {
		if (lecturer == null) {
			return;
		}
		idField.setText(lecturer.getId() != null ? lecturer.getId().toString() : "");
		nameField.setText(lecturer.getName());
		emailField.setText(lecturer.getEmail());
		phoneField.setText(lecturer.getPhone());
	}

	private Lecturer readLecturerForm(boolean requireId) {
		Integer id = parseId();
		if (requireId && id == null) {
			showError("Lecturer id is required");
			return null;
		}
		Lecturer lecturer = new Lecturer();
		lecturer.setId(id);
		lecturer.setName(nameField.getText());
		lecturer.setEmail(emailField.getText());
		lecturer.setPhone(phoneField.getText());
		return lecturer;
	}

	private Integer parseId() {
		String text = idField.getText();
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError("Lecturer id must be a number");
			return null;
		}
	}

	private void refreshLecturers() {
		if (lecturerTable != null) {
			lecturerTable.setItems(FXCollections.observableArrayList(lecturerService.findAll()));
		}
	}

	private void configureTable() {
		if (lecturerTable == null) {
			return;
		}
		TableColumn<Lecturer, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Lecturer, String> nameColumn = new TableColumn<>("Name");
		nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

		TableColumn<Lecturer, String> emailColumn = new TableColumn<>("Email");
		emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

		TableColumn<Lecturer, String> phoneColumn = new TableColumn<>("Phone");
		phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

		lecturerTable.getColumns().setAll(idColumn, nameColumn, emailColumn, phoneColumn);
		lecturerTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void clearForm() {
		idField.clear();
		nameField.clear();
		emailField.clear();
		phoneField.clear();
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
