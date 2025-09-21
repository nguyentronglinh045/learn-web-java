package com.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection utility class for SQL Server
 * Implements singleton pattern for connection management
 */
public class DatabaseConnection {

  private static final String SERVER_NAME = "DOAN-XEM";
  private static final String DATABASE_NAME = "WebJAVA";
  private static final String USERNAME = "nguyentronglinh045";
  private static final String PASSWORD = "nguyentronglinh045";

  // Multiple connection options to try with SQL Server Authentication
  private static final String[] CONNECTION_URLS = {
      // Option 1: Default port
      "jdbc:sqlserver://" + SERVER_NAME + ";databaseName=" + DATABASE_NAME +
          ";trustServerCertificate=true;encrypt=false;loginTimeout=30",

      // Option 2: Explicit port 1433
      "jdbc:sqlserver://" + SERVER_NAME + ":1433;databaseName=" + DATABASE_NAME +
          ";trustServerCertificate=true;encrypt=false;loginTimeout=30",

      // Option 3: Localhost
      "jdbc:sqlserver://localhost;databaseName=" + DATABASE_NAME +
          ";trustServerCertificate=true;encrypt=false;loginTimeout=30",

      // Option 4: Localhost with port
      "jdbc:sqlserver://localhost:1433;databaseName=" + DATABASE_NAME +
          ";trustServerCertificate=true;encrypt=false;loginTimeout=30"
  };

  private static DatabaseConnection instance;
  private Connection connection;
  private String workingConnectionUrl;

  /**
   * Private constructor to prevent instantiation
   */
  private DatabaseConnection() {
    loadDriver();
    establishConnection();
  }

  /**
   * Load SQL Server JDBC driver
   */
  private void loadDriver() {
    try {
      Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
      System.out.println("✅ SQL Server JDBC Driver loaded successfully");
    } catch (ClassNotFoundException e) {
      System.err.println("❌ SQL Server JDBC Driver not found: " + e.getMessage());
      System.err.println("Please ensure mssql-jdbc is in your classpath");
    }
  }

  /**
   * Try to establish connection with multiple options
   */
  private void establishConnection() {
    for (int i = 0; i < CONNECTION_URLS.length; i++) {
      String url = CONNECTION_URLS[i];
      System.out.println("🔄 Trying connection option " + (i + 1) + "...");
      System.out.println("   URL: " + url);

      try {
        this.connection = DriverManager.getConnection(url, USERNAME, PASSWORD);
        this.workingConnectionUrl = url;
        System.out.println("✅ Database connection established successfully!");
        System.out.println("   Using URL: " + url);
        System.out.println("   Username: " + USERNAME);
        return;
      } catch (SQLException e) {
        System.err.println("❌ Connection option " + (i + 1) + " failed: " + e.getMessage());
        if (i < CONNECTION_URLS.length - 1) {
          System.out.println("   Trying next option...");
        }
      }
    }

    System.err.println("❌ All connection options failed!");
    printTroubleshootingTips();
  }

  /**
   * Print troubleshooting tips
   */
  private void printTroubleshootingTips() {
    System.err.println("\n🔧 Troubleshooting Tips:");
    System.err.println("1. Verify SQL Server is running and accessible");
    System.err.println("2. Check server name: " + SERVER_NAME);
    System.err.println("3. Verify database exists: " + DATABASE_NAME);
    System.err.println("4. Check SQL Server Authentication:");
    System.err.println("   - Username: " + USERNAME);
    System.err.println("   - Ensure Mixed Mode Authentication is enabled");
    System.err.println("5. Check SQL Server Configuration Manager:");
    System.err.println("   - SQL Server Network Configuration");
    System.err.println("   - Protocols for MSSQLSERVER");
    System.err.println("   - Enable TCP/IP protocol");
    System.err.println("6. Verify TCP/IP port 1433 is enabled and accessible");
    System.err.println("7. Check Windows Firewall settings for port 1433");
    System.err.println("   - Enable TCP/IP protocol");
    System.err.println("6. Check Windows Firewall settings for port 1433");
    System.err.println("7. Try connecting with SQL Server Management Studio first");
  }

  /**
   * Get singleton instance of DatabaseConnection
   * 
   * @return DatabaseConnection instance
   */
  public static synchronized DatabaseConnection getInstance() {
    if (instance == null) {
      instance = new DatabaseConnection();
    }
    return instance;
  }

  /**
   * Get database connection
   * 
   * @return Connection object
   * @throws SQLException if connection fails
   */
  public Connection getConnection() throws SQLException {
    if (connection == null || connection.isClosed()) {
      try {
        if (workingConnectionUrl != null) {
          connection = DriverManager.getConnection(workingConnectionUrl, USERNAME, PASSWORD);
        } else {
          // Try to establish connection again
          establishConnection();
          if (connection == null) {
            throw new SQLException("Unable to establish database connection");
          }
        }
      } catch (SQLException e) {
        System.err.println("Failed to reconnect to database: " + e.getMessage());
        throw e;
      }
    }
    return connection;
  }

  /**
   * Close database connection
   */
  public void closeConnection() {
    try {
      if (connection != null && !connection.isClosed()) {
        connection.close();
        System.out.println("Database connection closed");
      }
    } catch (SQLException e) {
      System.err.println("Error closing database connection: " + e.getMessage());
    }
  }

  /**
   * Get current working connection URL
   * 
   * @return connection URL that worked
   */
  public String getWorkingConnectionUrl() {
    return workingConnectionUrl;
  }
}
