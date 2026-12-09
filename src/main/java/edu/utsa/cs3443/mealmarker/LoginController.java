package edu.utsa.cs3443.mealmarker;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;

import java.io.IOException;

/**
 * Controls the login screen and manages navigation to other screens.
 * Handles user authentication, account creation navigation, and
 * forgot password navigation.
 * @author Michael Garcia
 */
public class LoginController {

    /** Button used to submit the user's login credentials. */
    @FXML
    private Button loginButton;

    /** Button used to navigate to the account creation screen. */
    @FXML
    private Button createAccountButton;

    /**  Text field where the user enters their username. */
    @FXML
    private TextField usernameTextField;

    /** Password field where the user enters their password. */
    @FXML
    private PasswordField passwordTextField;

    /**
     * Authenticates the user using the entered username and password.
     * Displays an alert if either field is empty or the credentials
     * are incorrect. If authentication succeeds, loads the sidebar
     * screen and passes the authenticated user to its controller.
     */
    @FXML
    private void login() {
        String username = usernameTextField.getText();
        String password = passwordTextField.getText();

        // Check for empty fields
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Missing Information",
                    "Please enter both your username and password.");
            return;
        }

        User user = User.lookForUser(username, password);

        if (user != null) {
            showAlert("Login Successful",
                    "Welcome to Meal Marker, " + username + "!");
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/mealmarker/sidebar-view.fxml"));
                Parent root = loader.load();

                SideBarController sideBarController = loader.getController();
                sideBarController.initData(user);

                Stage stage = (Stage) loginButton.getScene().getWindow();
                stage.getScene().setRoot(root);
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        } else {
            showAlert("Login Failed",
                    "Incorrect username or password.");
        }
    }

    /**
     * Loads the account creation screen when the user selects
     * the Create Account button.
     * Displays an alert if the screen can't be loaded.
     */
    @FXML
    private void createAccount() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/mealmarker/create-account-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) createAccountButton.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error",
                    "Could not open the Create Account Screen.");
        }
    }

    /**
     * Loads the forgot password screen when the user selects
     * the Forgot Password option.
     * Displays an alert if the screen cannot be loaded.
     */
    @FXML
    private void forgotPassword() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/mealmarker/forgot-password-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error",
                    "Could not open the Forgot Password Screen.");
        }
    }

    /**
     * Displays an informational alert with the specified title and message.
     *
     * @param title the title displayed on the alert window
     * @param message the message displayed inside the alert
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
