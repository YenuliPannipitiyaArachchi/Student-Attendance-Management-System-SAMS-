package com.sams.ui;

import com.sams.model.Student;
import com.sams.service.StudentService;
import com.sams.service.StudentServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class StudentController {
	@FXML
	private TextField idField;

	@FXML
	private TextField nameField;

	@FXML
	private TextField regNumberField;

	@FXML
	private TextField courseIdField;

	@FXML
	private TextField emailField;

	@FXML
	private TextField phoneField;

	@FXML
	private TableView<Student> studentTable;

	@FXML
	private Label messageLabel;

	private final StudentService studentService;

	public StudentController() {
		this(new StudentServiceImpl());
	}

	public StudentController(StudentService studentService) {
		this.studentService = studentService;
	}

	@FXML
	private void initialize() {
		configureTable();
		refreshStudents();
		if (studentTable != null) {
			studentTable.getSelectionModel().selectedItemProperty()
					.addListener((observable, oldValue, selectedStudent) -> loadStudentToForm(selectedStudent));
		}
	}

	@FXML
	private void handleSave(ActionEvent event) {
		Student student = readStudentForm(false);
		if (student == null) {
			return;
		}
		int id = studentService.save(student);
		showInfo("Student saved with id " + id);
		refreshStudents();
		clearForm();
	}

	@FXML
	private void handleUpdate(ActionEvent event) {
		Student student = readStudentForm(true);
		if (student == null) {
			return;
		}
		boolean updated = studentService.update(student);
		showInfo(updated ? "Student updated" : "Student not updated");
		refreshStudents();
	}

	@FXML
	private void handleDelete(ActionEvent event) {
		Integer id = parseId();
		if (id == null) {
			showError("Student id is required");
			return;
		}
		boolean deleted = studentService.deleteById(id);
		showInfo(deleted ? "Student deleted" : "Student not deleted");
		refreshStudents();
		clearForm();
	}

	public ObservableList<Student> getStudents() {
		return FXCollections.observableArrayList(studentService.findAll());
	}

	public void loadStudentToForm(Student student) {
		if (student == null) {
			return;
		}
		idField.setText(student.getId() != null ? student.getId().toString() : "");
		nameField.setText(student.getName());
		regNumberField.setText(student.getRegNumber());
		courseIdField.setText(student.getCourseId() != null ? student.getCourseId().toString() : "");
		emailField.setText(student.getEmail());
		phoneField.setText(student.getPhone());
	}

	private Student readStudentForm(boolean requireId) {
		Integer id = parseId();
		if (requireId && id == null) {
			showError("Student id is required");
			return null;
		}
		Integer courseId = parseCourseId();
		if (courseIdField.getText() != null && !courseIdField.getText().isBlank() && courseId == null) {
			return null;
		}
		Student student = new Student();
		student.setId(id);
		student.setName(nameField.getText());
		student.setRegNumber(regNumberField.getText());
		student.setCourseId(courseId);
		student.setEmail(emailField.getText());
		student.setPhone(phoneField.getText());
		return student;
	}

	private Integer parseId() {
		String text = idField.getText();
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError("Student id must be a number");
			return null;
		}
	}

	private Integer parseCourseId() {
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

	private void refreshStudents() {
		if (studentTable != null) {
			studentTable.setItems(FXCollections.observableArrayList(studentService.findAll()));
		}
	}

	private void configureTable() {
		if (studentTable == null) {
			return;
		}
		TableColumn<Student, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Student, String> nameColumn = new TableColumn<>("Name");
		nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

		TableColumn<Student, String> regNumberColumn = new TableColumn<>("Reg No");
		regNumberColumn.setCellValueFactory(new PropertyValueFactory<>("regNumber"));

		TableColumn<Student, Integer> courseIdColumn = new TableColumn<>("Course ID");
		courseIdColumn.setCellValueFactory(new PropertyValueFactory<>("courseId"));

		TableColumn<Student, String> emailColumn = new TableColumn<>("Email");
		emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

		TableColumn<Student, String> phoneColumn = new TableColumn<>("Phone");
		phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));

		studentTable.getColumns().setAll(idColumn, nameColumn, regNumberColumn, courseIdColumn, emailColumn,
				phoneColumn);
		studentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void clearForm() {
		idField.clear();
		nameField.clear();
		regNumberField.clear();
		courseIdField.clear();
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
