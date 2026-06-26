package com.sams.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminDashboardController {
	@FXML
	private Label welcomeLabel;

	@FXML
	private Label statusLabel;

	@FXML
	private AnchorPane contentPane;

	@FXML
	private void initialize() {
		if (welcomeLabel != null) {
			welcomeLabel.setText(CurrentUserSession.getCurrentUser()
					.map(user -> "Welcome, " + user.getUsername())
					.orElse("Welcome"));
		}
		showCourseModule();
	}

	public boolean canAccessAdminModules() {
		return CurrentUserSession.isAdmin();
	}

	public boolean canAccessLecturerModules() {
		return CurrentUserSession.isAdmin() || CurrentUserSession.isLecturer();
	}

	@FXML
	private void showCourseModule() {
		loadModule("/fxml/course.fxml", "Courses");
	}

	@FXML
	private void showSubjectModule() {
		loadModule("/fxml/subject.fxml", "Subjects");
	}

	@FXML
	private void showStudentModule() {
		loadModule("/fxml/student.fxml", "Students");
	}

	@FXML
	private void showLecturerModule() {
		loadModule("/fxml/lecturer.fxml", "Lecturers");
	}

	@FXML
	private void showLecturerSubjectModule() {
		loadModule("/fxml/lecturer_subject.fxml", "Lecturer Subject Mapping");
	}

	@FXML
	private void showUserModule() {
		loadModule("/fxml/user.fxml", "Users");
	}

	@FXML
	private void showClassSessionModule() {
		loadModule("/fxml/class_session.fxml", "Class Scheduling");
	}

	@FXML
	private void showAttendanceModule() {
		loadModule("/fxml/attendance.fxml", "Attendance Marking");
	}

	@FXML
	private void showAttendanceReportModule() {
		loadModule("/fxml/attendance_report.fxml", "Attendance Reports");
	}

	@FXML
	private void handleLogout(ActionEvent event) {
		CurrentUserSession.clear();
		try {
			Parent root = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
			Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
			stage.setScene(new Scene(root));
			stage.setTitle("SAMS - Login");
			stage.show();
		} catch (IOException exception) {
			showStatus("Logout failed: " + exception.getMessage());
		}
	}

	private void loadModule(String resourcePath, String title) {
		try {
			Parent view = FXMLLoader.load(getClass().getResource(resourcePath));
			if (contentPane != null) {
				contentPane.getChildren().setAll(view);
				AnchorPane.setTopAnchor(view, 0.0);
				AnchorPane.setRightAnchor(view, 0.0);
				AnchorPane.setBottomAnchor(view, 0.0);
				AnchorPane.setLeftAnchor(view, 0.0);
			}
			showStatus(title + " loaded");
		} catch (IOException exception) {
			showStatus("Failed to load " + title + ": " + exception.getMessage());
		}
	}

	private void showStatus(String message) {
		if (statusLabel != null) {
			statusLabel.setText(message);
		}
	}
}
