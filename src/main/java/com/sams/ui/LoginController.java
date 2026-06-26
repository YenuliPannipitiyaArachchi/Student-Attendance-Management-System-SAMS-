package com.sams.ui;

import com.sams.model.Role;
import com.sams.model.User;
import com.sams.service.UserService;
import com.sams.service.UserServiceImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class LoginController {
	@FXML
	private TextField usernameField;

	@FXML
	private PasswordField passwordField;

	@FXML
	private Label messageLabel;

	private final UserService userService;

	public LoginController() {
		this(new UserServiceImpl());
	}

	public LoginController(UserService userService) {
		this.userService = userService;
	}

	@FXML
	private void initialize() {
		clearMessage();
	}

	@FXML
	private void handleLogin(ActionEvent event) {
		String username = usernameField.getText();
		String password = passwordField.getText();

		Optional<User> authenticatedUser = userService.authenticate(username, password);
		if (authenticatedUser.isEmpty()) {
			showError("Invalid username or password");
			return;
		}

		CurrentUserSession.setCurrentUser(authenticatedUser.get());
		openDashboard(event, authenticatedUser.get());
	}

	@FXML
	private void handleLogout(ActionEvent event) {
		CurrentUserSession.clear();
		clearForm();
		showInfo("Logged out");
	}

	public boolean canAccessAdminModules() {
		return CurrentUserSession.getCurrentUser()
				.map(User::getRole)
				.map(role -> role == Role.ADMIN)
				.orElse(false);
	}

	public boolean canAccessLecturerModules() {
		return CurrentUserSession.getCurrentUser()
				.map(User::getRole)
				.map(role -> role == Role.ADMIN || role == Role.LECTURER)
				.orElse(false);
	}

	private void clearForm() {
		if (usernameField != null) {
			usernameField.clear();
		}
		if (passwordField != null) {
			passwordField.clear();
		}
		clearMessage();
	}

	private void clearMessage() {
		if (messageLabel != null) {
			messageLabel.setText("");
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

	private void openDashboard(ActionEvent event, User user) {
		try {
			String dashboardResource = user.getRole() == Role.ADMIN
					? "/fxml/admin_dashboard.fxml"
					: "/fxml/lecturer_dashboard.fxml";
			FXMLLoader loader = new FXMLLoader(getClass().getResource(dashboardResource));
			Parent root = loader.load();
			Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
			stage.setScene(new Scene(root));
			stage.setTitle(user.getRole() == Role.ADMIN ? "SAMS - Admin Dashboard" : "SAMS - Lecturer Dashboard");
			stage.show();
		} catch (IOException exception) {
			showError("Login succeeded, but dashboard could not be opened: " + exception.getMessage());
		}
	}
}
