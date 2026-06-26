package com.sams.ui;

import com.sams.model.Attendance;
import com.sams.model.AttendanceStatus;
import com.sams.model.ClassSession;
import com.sams.model.Student;
import com.sams.service.AttendanceService;
import com.sams.service.AttendanceServiceImpl;
import com.sams.service.ClassSessionService;
import com.sams.service.ClassSessionServiceImpl;
import com.sams.service.StudentService;
import com.sams.service.StudentServiceImpl;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class AttendanceController {
	@FXML
	private TextField idField;

	@FXML
	private ComboBox<ClassSession> classSessionComboBox;

	@FXML
	private ComboBox<Student> studentComboBox;

	@FXML
	private ChoiceBox<AttendanceStatus> statusChoiceBox;

	@FXML
	private TableView<Attendance> attendanceTable;

	@FXML
	private Label messageLabel;

	private final AttendanceService attendanceService;
	private final StudentService studentService;
	private final ClassSessionService classSessionService;

	public AttendanceController() {
		this(new AttendanceServiceImpl(), new StudentServiceImpl(), new ClassSessionServiceImpl());
	}

	public AttendanceController(AttendanceService attendanceService, StudentService studentService,
			ClassSessionService classSessionService) {
		this.attendanceService = attendanceService;
		this.studentService = studentService;
		this.classSessionService = classSessionService;
	}

	@FXML
	private void initialize() {
		configureTable();
		if (statusChoiceBox != null) {
			statusChoiceBox.setItems(FXCollections.observableArrayList(AttendanceStatus.values()));
		}
		configureComboBoxes();
		refreshSupportLists();
		refreshAttendance();
		if (attendanceTable != null) {
			attendanceTable.getSelectionModel().selectedItemProperty().addListener(
					(observable, oldValue, selectedAttendance) -> loadAttendanceToForm(selectedAttendance));
		}
	}

	@FXML
	private void handleSave(ActionEvent event) {
		Attendance attendance = readAttendanceForm(false);
		if (attendance == null) {
			return;
		}
		int id = attendanceService.save(attendance);
		showInfo("Attendance saved with id " + id);
		refreshAttendance();
		clearForm();
	}

	@FXML
	private void handleUpdate(ActionEvent event) {
		Attendance attendance = readAttendanceForm(true);
		if (attendance == null) {
			return;
		}
		boolean updated = attendanceService.update(attendance);
		showInfo(updated ? "Attendance updated" : "Attendance not updated");
		refreshAttendance();
	}

	@FXML
	private void handleDelete(ActionEvent event) {
		Integer id = parseId();
		if (id == null) {
			showError("Attendance id is required");
			return;
		}
		boolean deleted = attendanceService.deleteById(id);
		showInfo(deleted ? "Attendance deleted" : "Attendance not deleted");
		refreshAttendance();
		clearForm();
	}

	@FXML
	private void handleMarkPresent(ActionEvent event) {
		markAttendance(AttendanceStatus.PRESENT);
	}

	@FXML
	private void handleMarkAbsent(ActionEvent event) {
		markAttendance(AttendanceStatus.ABSENT);
	}

	@FXML
	private void handleMarkLate(ActionEvent event) {
		markAttendance(AttendanceStatus.LATE);
	}

	public ObservableList<Attendance> getAttendanceRecords() {
		return FXCollections.observableArrayList(attendanceService.findAll());
	}

	public void loadAttendanceToForm(Attendance attendance) {
		if (attendance == null) {
			return;
		}
		idField.setText(attendance.getId() != null ? attendance.getId().toString() : "");
		if (classSessionComboBox != null) {
			classSessionComboBox.setValue(findClassSessionById(attendance.getClassSessionId()));
		}
		if (studentComboBox != null) {
			studentComboBox.setValue(findStudentById(attendance.getStudentId()));
		}
		if (statusChoiceBox != null) {
			statusChoiceBox.setValue(attendance.getStatus());
		}
	}

	public ObservableList<Attendance> getAttendanceByStudent(int studentId) {
		return FXCollections.observableArrayList(attendanceService.findByStudentId(studentId));
	}

	public ObservableList<Attendance> getAttendanceByClassSession(int classSessionId) {
		return FXCollections.observableArrayList(attendanceService.findByClassSessionId(classSessionId));
	}

	public ObservableList<Attendance> getAttendanceBySubject(int subjectId) {
		return FXCollections.observableArrayList(attendanceService.findBySubjectId(subjectId));
	}

	public ObservableList<Attendance> getAttendanceByCourse(int courseId) {
		return FXCollections.observableArrayList(attendanceService.findByCourseId(courseId));
	}

	public ObservableList<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
		return FXCollections.observableArrayList(attendanceService.findByDateRange(startDate, endDate));
	}

	public ObservableList<Attendance> getAttendanceByStudentAndDateRange(int studentId, LocalDate startDate,
			LocalDate endDate) {
		return FXCollections
				.observableArrayList(attendanceService.findByStudentAndDateRange(studentId, startDate, endDate));
	}

	private Attendance readAttendanceForm(boolean requireId) {
		Integer id = parseId();
		if (requireId && id == null) {
			showError("Attendance id is required");
			return null;
		}
		ClassSession classSession = classSessionComboBox == null ? null : classSessionComboBox.getValue();
		if (classSession == null) {
			showError("Class session is required");
			return null;
		}
		Student student = studentComboBox == null ? null : studentComboBox.getValue();
		if (student == null) {
			showError("Student is required");
			return null;
		}
		if (statusChoiceBox == null || statusChoiceBox.getValue() == null) {
			showError("Attendance status is required");
			return null;
		}
		Attendance attendance = new Attendance();
		attendance.setId(id);
		attendance.setClassSessionId(classSession.getId());
		attendance.setStudentId(student.getId());
		attendance.setStatus(statusChoiceBox.getValue());
		return attendance;
	}

	private void markAttendance(AttendanceStatus status) {
		ClassSession classSession = classSessionComboBox == null ? null : classSessionComboBox.getValue();
		if (classSession == null) {
			showError("Class session is required");
			return;
		}
		Student student = studentComboBox == null ? null : studentComboBox.getValue();
		if (student == null) {
			showError("Student is required");
			return;
		}
		boolean marked = attendanceService.markAttendance(classSession.getId(), student.getId(), status);
		showInfo(marked ? "Attendance marked as " + status : "Attendance update failed");
		refreshAttendance();
	}

	private Integer parseId() {
		String text = idField.getText();
		if (text == null || text.isBlank()) {
			return null;
		}
		try {
			return Integer.parseInt(text.trim());
		} catch (NumberFormatException ex) {
			showError("Attendance id must be a number");
			return null;
		}
	}

	private void refreshSupportLists() {
		if (classSessionComboBox != null) {
			classSessionComboBox.setItems(getClassSessionItems());
		}
		if (studentComboBox != null) {
			studentComboBox.setItems(getStudentItems());
		}
	}

	private ObservableList<ClassSession> getClassSessionItems() {
		return FXCollections.observableArrayList(classSessionService.findAll());
	}

	private ObservableList<Student> getStudentItems() {
		return FXCollections.observableArrayList(studentService.findAll());
	}

	private ClassSession findClassSessionById(Integer classSessionId) {
		if (classSessionId == null) {
			return null;
		}
		return getClassSessionItems().stream().filter(s -> classSessionId.equals(s.getId())).findFirst().orElse(null);
	}

	private Student findStudentById(Integer studentId) {
		if (studentId == null) {
			return null;
		}
		return getStudentItems().stream().filter(s -> studentId.equals(s.getId())).findFirst().orElse(null);
	}

	private void refreshAttendance() {
		if (attendanceTable != null) {
			attendanceTable.setItems(FXCollections.observableArrayList(attendanceService.findAll()));
		}
	}

	private void configureComboBoxes() {
		if (classSessionComboBox != null) {
			classSessionComboBox.setConverter(new StringConverter<ClassSession>() {
				@Override
				public String toString(ClassSession session) {
					return session == null ? null : formatClassSession(session);
				}

				@Override
				public ClassSession fromString(String string) {
					return null;
				}
			});
			classSessionComboBox.setCellFactory(listView -> new ListCell<>() {
				@Override
				protected void updateItem(ClassSession session, boolean empty) {
					super.updateItem(session, empty);
					setText(empty || session == null ? null : formatClassSession(session));
				}
			});
		}
		if (studentComboBox != null) {
			studentComboBox.setConverter(new StringConverter<Student>() {

				@Override
				public String toString(Student student) {
					return student == null ? null : formatStudent(student);
				}

				@Override
				public Student fromString(String string) {
					return null;
				}
			});
			studentComboBox.setCellFactory(listView -> new ListCell<>() {
				@Override
				protected void updateItem(Student student, boolean empty) {
					super.updateItem(student, empty);
					setText(empty || student == null ? null : formatStudent(student));
				}
			});
		}

	}

	private String formatClassSession(ClassSession session) {
		String date = session.getDate() != null ? session.getDate().toString() : "";
		String time = session.getTimeSlot() != null ? session.getTimeSlot() : "";
		return String.format("%d - %s %s", session.getId(), date, time).trim();
	}

	private String formatStudent(Student student) {
		return String.format("%d - %s", student.getId(), student.getName());
	}

	private void configureTable() {
		if (attendanceTable == null) {
			return;
		}
		TableColumn<Attendance, Integer> idColumn = new TableColumn<>("ID");
		idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

		TableColumn<Attendance, Integer> classSessionIdColumn = new TableColumn<>("Class Session ID");
		classSessionIdColumn.setCellValueFactory(new PropertyValueFactory<>("classSessionId"));

		TableColumn<Attendance, Integer> studentIdColumn = new TableColumn<>("Student ID");
		studentIdColumn.setCellValueFactory(new PropertyValueFactory<>("studentId"));

		TableColumn<Attendance, AttendanceStatus> statusColumn = new TableColumn<>("Status");
		statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

		attendanceTable.getColumns().setAll(idColumn, classSessionIdColumn, studentIdColumn, statusColumn);
		attendanceTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
	}

	private void clearForm() {
		idField.clear();
		if (classSessionComboBox != null) {
			classSessionComboBox.setValue(null);
		}
		if (studentComboBox != null) {
			studentComboBox.setValue(null);
		}
		if (statusChoiceBox != null) {
			statusChoiceBox.setValue(null);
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
