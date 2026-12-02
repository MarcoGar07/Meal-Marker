package edu.utsa.cs3443.mealmarker;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import model.User;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SideBarController {

    private static final String HOME_VIEW = "/edu/utsa/cs3443/mealmarker/home.fxml";
    private static final String BUDGET_NUTRITION_VIEW = "/edu/utsa/cs3443/mealmarker/budget-view.fxml";
    private static final String PROFILE_VIEW = "/edu/utsa/cs3443/mealmarker/profile-view.fxml";
    private static final String USER_GUIDE_VIEW = "/edu/utsa/cs3443/mealmarker/userguide.fxml";

    private User user;
    private HomeController homeController;
    private BudgetController budgetController;
    private ProfileController profileController;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label avatarInitialsLabel;

    @FXML
    private Button homeButton;

    @FXML
    private Button budgetButton;

    @FXML
    private Button profileButton;

    @FXML
    private Button userGuideButton;

    @FXML
    private SVGPath homeIcon;

    @FXML
    private SVGPath budgetIcon;

    @FXML
    private SVGPath profileIcon;

    @FXML
    private SVGPath userGuideIcon;

    @FXML
    private Button logoutButton;

    @FXML
    private StackPane contentPane;

    private final Map<String, Parent> viewCache = new HashMap<>();

    public void initData(User user) {
        this.user = user;
        refreshUserDisplay(user);
        viewCache.clear();
        budgetController = null;
        homeController = null;
        profileController = null;
        preloadBudgetView();
        loadView(HOME_VIEW);
    }

    private void preloadBudgetView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(BUDGET_NUTRITION_VIEW));
            if (loader.getLocation() != null) {
                Parent budgetView = loader.load();
                budgetController = loader.getController();
                budgetController.initData(user);
                viewCache.put(BUDGET_NUTRITION_VIEW, budgetView);
            }
        } catch (IOException e) {
            System.err.println("Error preloading budget view: " + e.getMessage());
        }
    }

    public void refreshUserDisplay(User updatedUser) {
        this.user = updatedUser;
        if (updatedUser == null) {
            return;
        }
        String name = updatedUser.getUsername() != null ? updatedUser.getUsername().trim() : "";
        userNameLabel.setText(name.isEmpty() ? "Student" : name);
        if (avatarInitialsLabel != null) {
            avatarInitialsLabel.setText(extractInitials(name));
        }
        if (budgetController != null) {
            budgetController.setUser(updatedUser);
        }
        if (homeController != null) {
            homeController.syncFromBudgetController();
        }
    }

    private String extractInitials(String name) {
        if (name == null || name.isBlank()) {
            return "MM";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + Character.toUpperCase(parts[0].charAt(0))
                    + Character.toUpperCase(parts[1].charAt(0)));
        }
        String single = parts[0];
        if (single.length() >= 2) {
            return single.substring(0, 2).toUpperCase();
        }
        return single.toUpperCase();
    }

    @FXML
    private void onHomeButtonClick() {
        navigateToHome();
    }

    @FXML
    private void onBudgetAndNutritionButtonClick() {
        navigateToBudget();
    }

    @FXML
    private void onProfileAndPreferencesButtonClick() {
        navigateToProfile();
    }

    @FXML
    private void onUserGuideButtonClick() {
        navigateToUserGuide();
    }

    public void navigateToHome() {
        loadView(HOME_VIEW);
    }

    public void navigateToBudget() {
        loadView(BUDGET_NUTRITION_VIEW);
    }

    public void navigateToProfile() {
        loadView(PROFILE_VIEW);
    }

    public void navigateToUserGuide() {
        loadView(USER_GUIDE_VIEW);
    }

    @FXML
    public void onLogoutButtonClick() {
        this.user = null;
        Stage stage = (Stage) logoutButton.getScene().getWindow();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/edu/utsa/cs3443/mealmarker/login-view.fxml"));
            Parent root = loader.load();
            viewCache.clear();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    private void updateActiveNav(String fxmlPath) {
        setNavState(homeButton, homeIcon, HOME_VIEW.equals(fxmlPath));
        setNavState(budgetButton, budgetIcon, BUDGET_NUTRITION_VIEW.equals(fxmlPath));
        setNavState(profileButton, profileIcon, PROFILE_VIEW.equals(fxmlPath));
        setNavState(userGuideButton, userGuideIcon, USER_GUIDE_VIEW.equals(fxmlPath));
    }

    private void setNavState(Button btn, SVGPath icon, boolean active) {
        if (btn == null) {
            return;
        }
        btn.getStyleClass().removeAll("sidebar-nav-btn", "sidebar-nav-btn-active");
        btn.getStyleClass().add(active ? "sidebar-nav-btn-active" : "sidebar-nav-btn");
        if (icon != null) {
            icon.setStroke(Color.web(active ? "#F15A22" : "#C8DCFF"));
        }
    }

    private void loadView(String fxmlPath) {
        try {
            Parent view = viewCache.get(fxmlPath);
            if (view == null) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                if (loader.getLocation() == null) {
                    throw new IOException("FXML resource not found on classpath: " + fxmlPath);
                }

                view = loader.load();

                if (HOME_VIEW.equals(fxmlPath)) {
                    homeController = loader.getController();
                    homeController.setSideBarController(this);
                    homeController.setBudgetController(budgetController);
                    if (budgetController != null) {
                        budgetController.setHomeController(homeController);
                    }
                }

                if (BUDGET_NUTRITION_VIEW.equals(fxmlPath)) {
                    budgetController = loader.getController();
                    budgetController.initData(user);
                    budgetController.setHomeController(homeController);
                }

                if (PROFILE_VIEW.equals(fxmlPath)) {
                    profileController = loader.getController();
                    if (profileController != null) {
                        profileController.setSideBarController(this);
                        profileController.initData(user);
                    }
                }

                viewCache.put(fxmlPath, view);
            }
            contentPane.getChildren().setAll(view);
            updateActiveNav(fxmlPath);

            if (BUDGET_NUTRITION_VIEW.equals(fxmlPath) && budgetController != null) {
                budgetController.setUser(user);
                budgetController.setHomeController(homeController);
            }

            if (HOME_VIEW.equals(fxmlPath) && homeController != null) {
                homeController.setBudgetController(budgetController);
                if (budgetController != null) {
                    budgetController.setHomeController(homeController);
                }
                homeController.syncFromBudgetController();
            }

        } catch (IOException e) {
            System.err.println("Error loading view: " + fxmlPath);
            e.printStackTrace();
        }
    }
}
