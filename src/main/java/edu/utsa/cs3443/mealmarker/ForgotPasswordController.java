package edu.utsa.cs3443.mealmarker;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;

/**
 * Controller for the Forgot Password screen.
 * Handles email validation, checks whether an account exists,
 * and displays password reset instructions to the user.
 * @author Michael Garcia
 */
public class ForgotPasswordController {

    /** Text field where the user enters their student email address. */
    @FXML
    private TextField emailTextField;

    /** Label used to display validation and status messages. */
    @FXML
    private Label statusLabel;

    /** Button used to submit the password reset request. */
    @FXML
    private Button resetPasswordButton;

    /** Button used to return to the Login screen. */
    @FXML
    private Button goBackButton;

    /**
     * Handles the password reset request.
     * Validates the entered email address and checks the users CSV file
     * to determine whether an account is associated with that email.
     * Displays the appropriate status message to the user.
     */
    @FXML
    private void onResetPasswordClick() {
        String email = emailTextField.getText() != null ? emailTextField.getText().trim() : "";

        if (email.isEmpty()) {
            statusLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 14px;");
            statusLabel.setText("Please enter your student email address.");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            statusLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 14px;");
            statusLabel.setText("Please enter a valid email address.");
            return;
        }

        boolean found = false;
        File file = new File("data/users.csv");
        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = line.split(",");
                if (fields.length > 2 && fields[2].trim().equalsIgnoreCase(email)) {
                    found = true;
                    break;
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }

        if (found) {
            statusLabel.setStyle("-fx-text-fill: #34775C; -fx-font-size: 14px;");
            statusLabel.setText("Password reset instructions have been sent to " + email + ".");
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Password Reset");
            alert.setHeaderText(null);
            alert.setContentText("If an account is associated with " + email + ", password reset instructions have been sent.");
            alert.showAndWait();
        } else {
            statusLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 14px;");
            statusLabel.setText("No account was found with that email address.");
        }
    }

    /**
     * Returns the user to the Login screen.
     * Loads the login FXML file and replaces the current scene root.
     */
    @FXML
    private void onGoBackClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/mealmarker/login-view.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) goBackButton.getScene().getWindow();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
