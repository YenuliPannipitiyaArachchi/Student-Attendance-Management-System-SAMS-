package com.sams.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
	private static final DBConnection INSTANCE = new DBConnection();

	private static final String URL = System.getProperty(
			"sams.db.url",
			"jdbc:mysql://localhost:3306/sams?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
	private static final String USERNAME = System.getProperty("sams.db.user", "root");
	private static final String PASSWORD = System.getProperty("sams.db.password", "");

	private DBConnection() {
	}

	public static DBConnection getInstance() {
		return INSTANCE;
	}

	public Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, USERNAME, PASSWORD);
	}
}
