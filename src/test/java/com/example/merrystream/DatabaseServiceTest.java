package com.example.merrystream;

import com.example.merrystream.services.DatabaseService;
import org.junit.jupiter.api.*;
import org.mockito.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class DatabaseServiceTest {

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private ResultSet mockResultSet;

    private DatabaseService databaseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        databaseService = new DatabaseService(mockConnection); // Use mocked connection
    }

    @Test
    void testLogInSuccessful() throws SQLException {
        // Mock the database behavior
        when(mockConnection.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?"))
                .thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true); // User exists

        // Call the method
        String result = databaseService.logIn("testuser", "password123");

        // Assertions
        assertEquals("Login successful! Welcome, testuser!", result);

        // Verify interactions
        verify(mockPreparedStatement).setString(1, "testuser");
        verify(mockPreparedStatement).setString(2, "password123");
        verify(mockPreparedStatement).executeQuery();
    }

    @Test
    void testLogInInvalidCredentials() throws SQLException {
        when(mockConnection.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?"))
                .thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false); // No user found

        String result = databaseService.logIn("testuser", "wrongpassword");

        assertEquals("Invalid username or password.", result);

        verify(mockPreparedStatement).setString(1, "testuser");
        verify(mockPreparedStatement).setString(2, "wrongpassword");
        verify(mockPreparedStatement).executeQuery();
    }

    @Test
    void testSignUpSuccessful() throws SQLException {
        // Mock the behavior for checking username existence
        PreparedStatement mockCheckStmt = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement("SELECT COUNT(*) FROM users WHERE username = ?"))
                .thenReturn(mockCheckStmt);
        when(mockCheckStmt.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(0); // Username does not exist

        // Mock the behavior for inserting the user
        PreparedStatement mockInsertStmt = mock(PreparedStatement.class);
        when(mockConnection.prepareStatement("INSERT INTO users (username, password, email) VALUES (?, ?, ?)"))
                .thenReturn(mockInsertStmt);

        // Call the method
        String result = databaseService.signUp("testuser", "password123", "test@example.com");

        // Assertions
        assertEquals("Sign-Up successful! Please log in.", result);

        // Verify interactions for SELECT query
        verify(mockCheckStmt, times(1)).setString(1, "testuser");
        verify(mockCheckStmt, times(1)).executeQuery();

        // Verify interactions for INSERT query
        verify(mockInsertStmt, times(1)).setString(1, "testuser");
        verify(mockInsertStmt, times(1)).setString(2, "password123");
        verify(mockInsertStmt, times(1)).setString(3, "test@example.com");
        verify(mockInsertStmt, times(1)).executeUpdate();
    }

    @Test
    void testSignUpDuplicateUsername() throws SQLException {
        when(mockConnection.prepareStatement("SELECT COUNT(*) FROM users WHERE username = ?"))
                .thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1); // Username already exists

        String result = databaseService.signUp("testuser", "password123", "test@example.com");

        assertEquals("Error: Username already exists!", result);

        verify(mockPreparedStatement).setString(1, "testuser");
        verify(mockPreparedStatement).executeQuery();
    }

    @Test
    void testGetUsers() throws SQLException {
        when(mockConnection.prepareStatement("SELECT * FROM users")).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);

        // Mock ResultSet
        when(mockResultSet.next()).thenReturn(true, false); // One row, then no more rows
        when(mockResultSet.getInt("id")).thenReturn(1);
        when(mockResultSet.getString("username")).thenReturn("testuser");
        when(mockResultSet.getString("email")).thenReturn("test@example.com");

        databaseService.getUsers();

        verify(mockPreparedStatement).executeQuery();
        verify(mockResultSet, times(2)).next(); // One row of data
    }


}
