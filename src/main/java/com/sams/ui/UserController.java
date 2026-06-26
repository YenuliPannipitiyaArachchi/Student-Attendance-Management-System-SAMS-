package com.sams.ui;

import com.sams.model.Role;
import com.sams.model.User;
import com.sams.service.UserService;
import com.sams.service.UserServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class UserController {
	@FXML
	private TextField idField;

	@FXML
	private TextField usernameField;

	@FXML
	private TextField passwordField;

	@FXML
	private ComboBox<Role> roleComboBox;

	@FXML
	private TableView<User> userTable;

	@FXML
	private Label messageLabel;

	private final UserService userService;

	public UserController() {
		this(new UserServiceImpl());
	}

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@FXML
	private void initialize() {
		configureTable();
		configureRoleComboBox();
		refreshUsers();
		if (userTable != null) {
			userTable.getSelectionModel().selectedItemProperty().addListener(
					(observable, oldValue, selectedUser) -> loadUserToForm(selectedUser));
		}
	}

	@FXML
	private void handleSave(ActionEvent event) {
		User user = readUserForm(false);
		if (user == null) {
			return;
		}
		int id = userService.save(user);
		showInfo("User saved with id " + id);
		refreshUsers();
		clearForm();
	}

	@FXML
	private void handleUpdate(ActionEvent event) {
		User user = readUserForm(true);
		if (user == null) {
			return;
		}
		boolean updated = userService.update(user);
		showInfo(updated ? "User updated" : "User not updated");
		refreshUsers();
	}

	@FXML
	private void handleDelete(ActionEvent event) {
		Integer id = parseId();
		if (id == null) {
			showError("User id is required");
			return;
		}
		boolean deleted = userService.deleteById(id);
		showInfo(deleted ? "User deleted" : "User not deleted");
		refreshUsers();
		clearForm();
	}

	@FXML
	private void handleRefresh(ActionEvent event) {
		refreshUsers();
	}

	public void loadUserToForm(User user) {
		if (user == null) {
			return;
		}
		idField.setText(user.getId() != null ? user.getId().toString() : "");
		usernameField.setText(user.getUsername());
		passwordField.setText(user.getPassword());
		if (roleComboBox != null) {
			roleComboBox.setValue(user.getRole());
		}
	}

	private User readUserForm(boolean requireId) {
		Integer id = parseId();
		if (requireId && id == null) {
			showError("User id is required");
			return null;
		}
		String username = usernameField.getText();
		if (username == null || username.isBlank()) {
			showError("Username is required");
			return null;
		}
		String password = passwordField.getText();
		if (password == null || password.isBlank()) {
			showError("Password is required");
			return null;
		}
		Role role = roleComboBox == null ? null : roleComboBox.getValue();
		if (role == null) {
			showError("Role is required");
			return null;
		}

		User user = new User();
		user.setId(id);
		user.setUsername(username);
		user.setPassword(password);
		user.setRole(role);
		return user;
	}

	private Integer parseId() {
		String text = idField.getText();
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError("User id must be a number");
			return null;
		}
	}

	private void refreshUsers() {
		if (userTable != null) {
			userTable.setItems(FXCollections.observableArrayList(userService.findAll()));
		}
	}

	private void configureTable() {
		if (userTable == null) {
			return;
		}

		TableColumn<User, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<User, String> usernameColumn = new TableColumn<>("Username");
		usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));

		TableColumn<User, Role> roleColumn = new TableColumn<>("Role");
		roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

		userTable.getColumns().setAll(idColumn, usernameColumn, roleColumn);
		userTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void configureRoleComboBox() {
		if (roleComboBox != null) {
			roleComboBox.setItems(FXCollections.observableArrayList(Role.values()));
		}
	}

	private void clearForm() {
		idField.clear();
		usernameField.clear();
		passwordField.clear();
		if (roleComboBox != null) {
			roleComboBox.setValue(null);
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
