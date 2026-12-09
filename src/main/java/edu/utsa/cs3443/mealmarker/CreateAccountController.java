package edu.utsa.cs3443.mealmarker;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import model.User;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Controller for the Create Account screen.
 * Handles account registration, input validation, duplicate checking,
 * and saving new user information to the users CSV file.
 * @author Michael Garcia
 */
public class CreateAccountController {

    /** Stores the list of registered users. */
    private ArrayList<User> allUsers;

    /** Button used to submit the account creation form. */
    @FXML
    private Button createAccountButton;

    /** Text field for entering a username. */
    @FXML
    private TextField usernameTextField;

    /** Text field for entering a student ID. */
    @FXML
    private TextField studentIDTextField;

    /** Label that displays username availability messages. */
    @FXML
    private Label usernameLabel;

    /** Label that displays student ID availability messages. */
    @FXML
    private Label studentIDLabel;

    /** Label that displays email availability messages. */
    @FXML
    private Label emailLabel;

    /** Text field for entering a student email address. */
    @FXML
    private TextField emailTextField;

    /** Password field for entering a new password. */
    @FXML
    private PasswordField passwordTextField;

    /** Password field for confirming the new password. */
    @FXML
    private PasswordField confirmPasswordTextField;

    /**
     * Initalizes the Create Account screen.
     * Loads existing users and adds listeners to check whether
     * the entered username, student ID, and email are already taken.
     */
    @FXML
    public void initialize() {
        allUsers = new ArrayList<>();
        loadAllUsers();
        usernameTextField.textProperty().addListener((obs, oldVal, newVal) -> findUsername(newVal));
        studentIDTextField.textProperty().addListener((obs, oldVal, newVal) -> findStudentID(newVal));
        emailTextField.textProperty().addListener((obs, oldVal, newVal) -> findEmail(newVal));
    }

    /**
     * Validates the registration information and creates a new account.
     * Hashes the password, saves the new user, and returns to the login screen.
     */
    @FXML
    private void createAccount() {
        String username = usernameTextField.getText().trim();
        String studentID = studentIDTextField.getText().trim();
        String email = emailTextField.getText().trim();
        String password = passwordTextField.getText();
        String confirmPassword = confirmPasswordTextField.getText();

        // Check for empty fields
        if (username.isEmpty() || studentID.isEmpty()
                || email.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty()) {
            showAlert("Missing information", "Please complete all fields.");
            return;
        }

        // Disallow commas in any input field to protect CSV column alignment
        if (username.contains(",") || studentID.contains(",")
                || email.contains(",") || password.contains(",")
                || confirmPassword.contains(",")) {
            showAlert("Invalid Character", "Commas (,) are not allowed in any field.");
            return;
        }

        // Check email format
        if (!email.contains("@") || !email.contains(".")) {
            showAlert("Invalid Email", "Please enter a valid email address.");
            return;
        }

        // Check password confirmation
        if (!password.equals(confirmPassword)) {
            showAlert("Password Mismatch", "Your passwords do not match.");
            return;
        }

        boolean usernameTaken = findUsername(username);
        boolean idTaken = findStudentID(studentID);
        boolean emailTaken = findEmail(email);

        if (usernameTaken || idTaken || emailTaken) {
            return;
        }

        String hashedPassword = User.hashFunction(password);
        User user = new User(username, studentID, email, hashedPassword, 0.0, new ArrayList<String>());
        allUsers.add(user);
        saveAllUsers();

        showAlert("Account Created", "Welcome to Meal Marker, " + username + "!");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/mealmarker/login-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) createAccountButton.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Returns the user to the Login screen.
     * Loads the login FXML file and replaces the current scene root.
     */
    @FXML
    private void backToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    CreateAccountController.class.getResource(
                            "/edu/utsa/cs3443/mealmarker/login-view.fxml"
                    )
            );

            Stage stage = (Stage) usernameTextField.getScene().getWindow();
            stage.getScene().setRoot(loader.load());
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Could not return to the Login Screen.");
        }
    }

    /**
     * Displays an informational alert dialog.
     *
     * @param title the title displayed on the alert window
     * @param message the message displayed inside the alert.
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Converts a CSV line into a User object.
     *
     * @param line the CSV line containing user information
     * @return a User object created from the CSV data
     */
    public User convertLineToUser(String line) {
        String[] content = line.split(",");
        String username = content.length > 0 ? content[0] : "";
        String studentID = content.length > 1 ? content[1] : "";
        String studentEmail = content.length > 2 ? content[2] : "";
        String password = content.length > 3 ? content[3] : "";
        double budget = content.length > 4 && !content[4].isEmpty() ? Double.parseDouble(content[4]) : 0.0;

        ArrayList<String> preferencesTemp = new ArrayList<>();
        for (int i = 5; i < content.length; i++) {
            preferencesTemp.add(content[i]);
        }

        User user = new User();
        user.setUsername(username);
        user.setStudentID(studentID);
        user.setStudentEmail(studentEmail);
        user.setPassword(password);
        user.setBudget(budget);
        user.setUserPreferences(preferencesTemp);
        return user;
    }

    /**
     * Loads all registered users from the users CSV file.
     * Skips the header row and converts each remaining line into a User object.
     */
    public void loadAllUsers() {
        allUsers.clear();
        File file = new File("data/users.csv");
        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (!line.trim().isEmpty()) {
                    User user = convertLineToUser(line);
                    allUsers.add(user);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    /**
     * Saves all registered users to the users CSV file.
     * Writes a header row followed by each user's information.
     */
    public void saveAllUsers() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter("data/users.csv"));
            bw.write("username,studentID,studentEmail,password,budget,preferences\n");
            for (User user : allUsers) {
                bw.write(convertUserToLine(user) + "\n");
            }
            bw.close();
        } catch (Exception e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    /**
     * Converts a User object into a CSV-formatted string.
     *
     * @param user the User object to convert
     * @return a comma-separated string containing the user's information
     */
    public String convertUserToLine(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append(user.getUsername()).append(",")
                .append(user.getStudentID()).append(",")
                .append(user.getStudentEmail()).append(",")
                .append(user.getPassword()).append(",")
                .append(user.getBudget());
        if (user.getPreferences() != null) {
            for (String pref : user.getPreferences()) {
                sb.append(",").append(pref);
            }
        }
        return sb.toString();
    }

    /**
     * Checks whether a username is already registered
     *
     * @param username the username to check
     * @return true if the username is taken; false otherwise
     */
    public boolean findUsername(String username) {
        username = username.trim();
        for (User user : allUsers) {
            if (user.getUsername() != null && user.getUsername().equals(username)) {
                usernameLabel.setText("Username is taken");
                return true;
            }
        }
        usernameLabel.setText("");
        return false;
    }

    /**
     * Chekcs whether a student ID is already registered
     *
     * @param studentID the student ID to check
     * @return true if the student ID is taken; false otherwise
     */
    public boolean findStudentID(String studentID) {
        studentID = studentID.trim();
        for (User user : allUsers) {
            if (user.getStudentID() != null && user.getStudentID().equals(studentID)) {
                studentIDLabel.setText("Student ID is taken");
                return true;
            }
        }
        studentIDLabel.setText("");
        return false;
    }

    /**
     * Checks whether an email address is already registered.
     *
     * @param email the email address to check
     * @return true if email is taken; false otherwise
     */
    public boolean findEmail(String email) {
        email = email.trim();
        for (User user : allUsers) {
            if (user.getStudentEmail() != null && user.getStudentEmail().equals(email)) {
                emailLabel.setText("Email is taken");
                return true;
            }
        }
        emailLabel.setText("");
        return false;
    }
}