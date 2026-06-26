package com.sams.ui;

import com.sams.model.Course;
import com.sams.service.CourseService;
import com.sams.service.CourseServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class CourseController {
	@FXML
	private TextField idField;

	@FXML
	private TextField nameField;

	@FXML
	private TextArea descriptionArea;

	@FXML
	private TableView<Course> courseTable;

	@FXML
	private Label messageLabel;

	private final CourseService courseService;

	public CourseController() {
		this(new CourseServiceImpl());
	}

	public CourseController(CourseService courseService) {
		this.courseService = courseService;
	}

	@FXML
	private void initialize() {
		configureTable();
		refreshCourses();
		if (courseTable != null) {
			courseTable.getSelectionModel().selectedItemProperty()
					.addListener((observable, oldValue, selectedCourse) -> loadCourseToForm(selectedCourse));
		}
	}

	@FXML
	private void handleSave(ActionEvent event) {
		Course course = readCourseForm(false);
		if (course == null) {
			return;
		}
		int id = courseService.save(course);
		showInfo("Course saved with id " + id);
		refreshCourses();
		clearForm();
	}

	@FXML
	private void handleUpdate(ActionEvent event) {
		Course course = readCourseForm(true);
		if (course == null) {
			return;
		}
		boolean updated = courseService.update(course);
		showInfo(updated ? "Course updated" : "Course not updated");
		refreshCourses();
	}

	@FXML
	private void handleDelete(ActionEvent event) {
		Integer id = parseId();
		if (id == null) {
			showError("Course id is required");
			return;
		}
		boolean deleted = courseService.deleteById(id);
		showInfo(deleted ? "Course deleted" : "Course not deleted");
		refreshCourses();
		clearForm();
	}

	@FXML
	private void handleRefresh(ActionEvent event) {
		refreshCourses();
	}

	public void loadCourseToForm(Course course) {
		if (course == null) {
			return;
		}
		idField.setText(course.getId() != null ? course.getId().toString() : "");
		nameField.setText(course.getName());
		descriptionArea.setText(course.getDescription());
	}

	public ObservableList<Course> getCourses() {
		return FXCollections.observableArrayList(courseService.findAll());
	}

	private Course readCourseForm(boolean requireId) {
		Integer id = parseId();
		if (requireId && id == null) {
			showError("Course id is required");
			return null;
		}
		Course course = new Course();
		course.setId(id);
		course.setName(nameField.getText());
		course.setDescription(descriptionArea.getText());
		return course;
	}

	private Integer parseId() {
		String text = idField.getText();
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

	private void refreshCourses() {
		if (courseTable != null) {
			List<Course> courses = courseService.findAll();
			courseTable.setItems(FXCollections.observableArrayList(courses));
		}
	}

	private void configureTable() {
		if (courseTable == null) {
			return;
		}
		TableColumn<Course, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Course, String> nameColumn = new TableColumn<>("Name");
		nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

		TableColumn<Course, String> descriptionColumn = new TableColumn<>("Description");
		descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

		courseTable.getColumns().setAll(idColumn, nameColumn, descriptionColumn);
		courseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void clearForm() {
		idField.clear();
		nameField.clear();
		descriptionArea.clear();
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
