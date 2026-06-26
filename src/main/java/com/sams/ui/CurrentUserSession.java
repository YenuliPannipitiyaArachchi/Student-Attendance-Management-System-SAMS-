package com.sams.ui;

import com.sams.model.Role;
import com.sams.model.User;

import java.util.Optional;

public final class CurrentUserSession {
	private static User currentUser;

	private CurrentUserSession() {
	}

	public static void setCurrentUser(User user) {
		currentUser = user;
	}

	public static Optional<User> getCurrentUser() {
		return Optional.ofNullable(currentUser);
	}

	public static void clear() {
		currentUser = null;
	}

	public static boolean isLoggedIn() {
		return currentUser != null;
	}

	public static boolean isAdmin() {
		return currentUser != null && currentUser.getRole() == Role.ADMIN;
	}

	public static boolean isLecturer() {
		return currentUser != null && currentUser.getRole() == Role.LECTURER;
	}
}
