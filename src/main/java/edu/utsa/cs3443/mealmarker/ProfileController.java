package edu.utsa.cs3443.mealmarker;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import model.User;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class ProfileController {

    private User user;
    private String currentUsername;
    private ArrayList<User> allUsers = new ArrayList<>();
    private ArrayList<String> selectedPrefernces = new ArrayList<>();
    private SideBarController sideBarController;
    private boolean dietDropdownExpanded = false;

    @FXML
    private Button confirmChangesButton;

    @FXML
    private CheckBox glutenFreeCheck;
    @FXML
    private CheckBox vegetarianCheck;
    @FXML
    private CheckBox veganCheck;
    @FXML
    private CheckBox pescatarianCheck;
    @FXML
    private CheckBox highProteinCheck;
    @FXML
    private CheckBox eggsCheck;
    @FXML
    private CheckBox peanutsCheck;
    @FXML
    private CheckBox soyCheck;
    @FXML
    private CheckBox wheatCheck;
    @FXML
    private CheckBox fishCheck;
    @FXML
    private CheckBox shellfishCheck;

    @FXML
    private VBox dietDropdownContent;

    @FXML
    private SVGPath dietChevronIcon;

    @FXML
    private Label usernameIsTaken;

    @FXML
    private Label idTakenLabel;

    @FXML
    private Label emailTakenLabel;

    @FXML
    private TextField studentEmailTextField;

    @FXML
    private TextField studentIDTextField;

    @FXML
    private PasswordField studentPassword;

    @FXML
    private TextField usernameTextField;

    public void setSideBarController(SideBarController sideBarController) {
        this.sideBarController = sideBarController;
    }

    public void initData(User user) {
        this.user = user;
        if (user == null) {
            return;
        }
        usernameTextField.setText(user.getUsername());
        studentIDTextField.setText(user.getStudentID());
        studentEmailTextField.setText(user.getStudentEmail());
        if (studentPassword != null) {
            studentPassword.clear();
        }
        loadAllUsers();
        selectedPrefernces = user.getPreferences() != null ? new ArrayList<>(user.getPreferences()) : new ArrayList<>();
        currentUsername = user.getUsername();
        setPreferencesDropdown();
    }

    @FXML
    private void initialize() {
        if (usernameTextField == null) {
            initData(null);
        }
    }

    @FXML
    private void onToggleDietDropdown() {
        dietDropdownExpanded = !dietDropdownExpanded;
        if (dietDropdownContent != null) {
            dietDropdownContent.setVisible(dietDropdownExpanded);
            dietDropdownContent.setManaged(dietDropdownExpanded);
        }
        if (dietChevronIcon != null) {
            dietChevronIcon.setContent(dietDropdownExpanded ? "M4 13L10 7L16 13" : "M4 7L10 13L16 7");
        }
    }

    @FXML
    void onConfirmChangesButtonClick(ActionEvent event) {
        usernameIsTaken.setText("");
        if (idTakenLabel != null) idTakenLabel.setText("");
        if (emailTakenLabel != null) emailTakenLabel.setText("");

        String newEmail = studentEmailTextField.getText();
        String newID = studentIDTextField.getText();
        String newPasswordInput = studentPassword.getText();
        String newUsername = usernameTextField.getText();

        if (!isUsernameTaken(newUsername, currentUsername)) {
            String existingPassword = (this.user != null) ? this.user.getPassword() : "";
            String finalPassword = (newPasswordInput != null && !newPasswordInput.isEmpty())
                    ? User.hashFunction(newPasswordInput)
                    : existingPassword;

            updateUser(currentUsername, newUsername, finalPassword, newID, newEmail);
            currentUsername = newUsername;
            if (studentPassword != null) {
                studentPassword.clear();
            }

            if (sideBarController != null) {
                sideBarController.refreshUserDisplay(this.user);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Profile Updated");
                alert.setHeaderText(null);
                alert.setContentText("Your profile and dietary preferences have been saved.");
                alert.showAndWait();
            } else {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/mealmarker/userguide.fxml"));
                    Parent root = loader.load();
                    Stage stage = (Stage) confirmChangesButton.getScene().getWindow();
                    stage.getScene().setRoot(root);
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
        } else {
            usernameIsTaken.setText("Username is already taken");
        }
    }

    public void updateUser(String currentUsername, String newUsername, String newPassword, String newID, String newEmail) {
        ArrayList<String> updatedPrefs = new ArrayList<>(selectedPrefernces);
        if (this.user != null) {
            this.user.setUsername(newUsername);
            this.user.setPassword(newPassword);
            this.user.setStudentID(newID);
            this.user.setStudentEmail(newEmail);
            this.user.setUserPreferences(updatedPrefs);
        }
        User existingUser = findUser(currentUsername);
        if (existingUser != null && existingUser != this.user) {
            existingUser.setUsername(newUsername);
            existingUser.setPassword(newPassword);
            existingUser.setStudentID(newID);
            existingUser.setStudentEmail(newEmail);
            existingUser.setUserPreferences(new ArrayList<>(updatedPrefs));
        }
        saveAllUsers();
    }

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
                    User loaded = convertLineToUser(line);
                    allUsers.add(loaded);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    public void saveAllUsers() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("data/users.csv"))) {
            bw.write("username,studentID,studentEmail,password,budget,preferences\n");
            for (User u : allUsers) {
                bw.write(convertUserToLine(u) + "\n");
            }
        } catch (Exception e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    public User findUser(String username) {
        for (User u : allUsers) {
            if (u.getUsername() != null && u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }

    public boolean isUsernameTaken(String newUsername, String currentUsername) {
        if (newUsername == null || newUsername.isBlank()) {
            return true;
        }
        if (!newUsername.equals(currentUsername) && findUser(newUsername) != null) {
            return true;
        }
        return false;
    }

    public String convertUserToLine(User u) {
        StringBuilder sb = new StringBuilder();
        sb.append(u.getUsername()).append(",").append(u.getStudentID()).append(",").append(u.getStudentEmail()).append(",")
                .append(u.getPassword()).append(",").append(u.getBudget());
        if (u.getPreferences() != null) {
            for (String pref : u.getPreferences()) {
                sb.append(",").append(pref);
            }
        }
        return sb.toString();
    }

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

        User parsed = new User();
        parsed.setUsername(username);
        parsed.setStudentID(studentID);
        parsed.setStudentEmail(studentEmail);
        parsed.setPassword(password);
        parsed.setBudget(budget);
        parsed.setUserPreferences(preferencesTemp);
        return parsed;
    }

    public void setPreferencesDropdown() {
        clearAllCheckBoxes();
        if (user == null || user.getPreferences() == null) {
            return;
        }
        ArrayList<String> prefs = user.getPreferences();
        if (glutenFreeCheck != null) glutenFreeCheck.setSelected(prefs.contains("Gluten-free"));
        if (vegetarianCheck != null) vegetarianCheck.setSelected(prefs.contains("Vegetarian"));
        if (veganCheck != null) veganCheck.setSelected(prefs.contains("Vegan"));
        if (pescatarianCheck != null) pescatarianCheck.setSelected(prefs.contains("Pescatarian"));
        if (highProteinCheck != null) highProteinCheck.setSelected(prefs.contains("High protein"));
        if (eggsCheck != null) eggsCheck.setSelected(prefs.contains("Eggs"));
        if (peanutsCheck != null) peanutsCheck.setSelected(prefs.contains("Peanuts"));
        if (soyCheck != null) soyCheck.setSelected(prefs.contains("Soy"));
        if (wheatCheck != null) wheatCheck.setSelected(prefs.contains("Wheat"));
        if (fishCheck != null) fishCheck.setSelected(prefs.contains("Fish"));
        if (shellfishCheck != null) shellfishCheck.setSelected(prefs.contains("Shellfish"));
    }

    public void onCheckBoxButtonClicked(ActionEvent event) {
        CheckBox clicked = (CheckBox) event.getSource();
        String pref = clicked.getText();
        if (clicked.isSelected()) {
            if (!selectedPrefernces.contains(pref)) {
                selectedPrefernces.add(pref);
            }
        } else {
            selectedPrefernces.remove(pref);
        }
        if (this.user != null) {
            this.user.setUserPreferences(new ArrayList<>(selectedPrefernces));
        }
        if (sideBarController != null) {
            sideBarController.refreshUserDisplay(this.user);
        }
    }

    private void clearAllCheckBoxes() {
        CheckBox[] boxes = {
                glutenFreeCheck, vegetarianCheck, veganCheck, pescatarianCheck, highProteinCheck,
                eggsCheck, peanutsCheck, soyCheck, wheatCheck, fishCheck, shellfishCheck
        };
        for (CheckBox box : boxes) {
            if (box != null) {
                box.setSelected(false);
            }
        }
    }
}