package com.sams.ui;

import com.sams.model.Attendance;
import com.sams.service.AttendanceService;
import com.sams.service.AttendanceServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class AttendanceReportController {
	@FXML
	private TextField studentIdField;

	@FXML
	private TextField subjectIdField;

	@FXML
	private TextField courseIdField;

	@FXML
	private DatePicker startDatePicker;

	@FXML
	private DatePicker endDatePicker;

	@FXML
	private TableView<Attendance> reportTable;

	@FXML
	private Label messageLabel;

	private final AttendanceService attendanceService;

	public AttendanceReportController() {
		this(new AttendanceServiceImpl());
	}

	public AttendanceReportController(AttendanceService attendanceService) {
		this.attendanceService = attendanceService;
	}

	@FXML
	private void initialize() {
		configureTable();
		refreshAll();
	}

	@FXML
	private void handleLoadAll() {
		refreshAll();
	}

	@FXML
	private void handleFilterByStudent() {
		Integer studentId = parseRequiredId(studentIdField, "Student id");
		if (studentId == null) {
			return;
		}
		setReport(attendanceService.findByStudentId(studentId));
	}

	@FXML
	private void handleFilterBySubject() {
		Integer subjectId = parseRequiredId(subjectIdField, "Subject id");
		if (subjectId == null) {
			return;
		}
		setReport(attendanceService.findBySubjectId(subjectId));
	}

	@FXML
	private void handleFilterByCourse() {
		Integer courseId = parseRequiredId(courseIdField, "Course id");
		if (courseId == null) {
			return;
		}
		setReport(attendanceService.findByCourseId(courseId));
	}

	@FXML
	private void handleFilterByDateRange() {
		LocalDate startDate = startDatePicker.getValue();
		LocalDate endDate = endDatePicker.getValue();
		setReport(attendanceService.findByDateRange(startDate, endDate));
	}

	@FXML
	private void handleFilterByStudentAndDateRange() {
		Integer studentId = parseRequiredId(studentIdField, "Student id");
		if (studentId == null) {
			return;
		}
		LocalDate startDate = startDatePicker.getValue();
		LocalDate endDate = endDatePicker.getValue();
		setReport(attendanceService.findByStudentAndDateRange(studentId, startDate, endDate));
	}

	public ObservableList<Attendance> getReportItems() {
		return FXCollections.observableArrayList(attendanceService.findAll());
	}

	private void refreshAll() {
		setReport(attendanceService.findAll());
	}

	private void setReport(Iterable<Attendance> attendances) {
		ObservableList<Attendance> items = FXCollections.observableArrayList();
		for (Attendance attendance : attendances) {
			items.add(attendance);
		}
		if (reportTable != null) {
			reportTable.setItems(items);
		}
		showInfo("Report loaded: " + items.size() + " record(s)");
	}

	private void configureTable() {
		if (reportTable == null) {
			return;
		}
		TableColumn<Attendance, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Attendance, Integer> classSessionIdColumn = new TableColumn<>("Class Session ID");
		classSessionIdColumn.setCellValueFactory(new PropertyValueFactory<>("classSessionId"));

		TableColumn<Attendance, Integer> studentIdColumn = new TableColumn<>("Student ID");
		studentIdColumn.setCellValueFactory(new PropertyValueFactory<>("studentId"));

		TableColumn<Attendance, String> statusColumn = new TableColumn<>("Status");
		statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

		reportTable.getColumns().setAll(idColumn, classSessionIdColumn, studentIdColumn, statusColumn);
		reportTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void showInfo(String message) {
		if (messageLabel != null) {
			messageLabel.setStyle("-fx-text-fill: #1b5e20;");
			messageLabel.setText(message);
		}
	}

	private Integer parseRequiredId(TextField field, String fieldName) {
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

	private void showError(String message) {
		if (messageLabel != null) {
			messageLabel.setStyle("-fx-text-fill: #b71c1c;");
			messageLabel.setText(message);
		}
	}
}