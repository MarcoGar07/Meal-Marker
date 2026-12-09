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

/**
 * Controller managing the application's navigation sidebar and main content container.
 * Coordinates view caching, lazy loading of FXML views, controller cross-references
 * (HomeController, BudgetController, and ProfileController), active navigation styling,
 * user profile display updates, and logging out to the login screen.
 * @author Marco Garcia
 */
public class SideBarController {

    /** Classpath resource path for the home view FXML. */
    private static final String HOME_VIEW = "/edu/utsa/cs3443/mealmarker/home.fxml";

    /** Classpath resource path for the budget and nutrition view FXML. */
    private static final String BUDGET_NUTRITION_VIEW = "/edu/utsa/cs3443/mealmarker/budget-view.fxml";

    /** Classpath resource path for the profile and preferences view FXML. */
    private static final String PROFILE_VIEW = "/edu/utsa/cs3443/mealmarker/profile-view.fxml";

    /** Classpath resource path for the user guide view FXML. */
    private static final String USER_GUIDE_VIEW = "/edu/utsa/cs3443/mealmarker/userguide.fxml";

    /** Currently authenticated user displayed and propagated across views. */
    private User user;

    /** Controller instance for the loaded home view, if initialized. */
    private HomeController homeController;

    /** Controller instance for the loaded budget view, if initialized. */
    private BudgetController budgetController;

    /** Controller instance for the loaded profile view, if initialized. */
    private ProfileController profileController;

    /** Label displaying the current user's username or a fallback label. */
    @FXML
    private Label userNameLabel;

    /** Label displaying one or two uppercase initials derived from the user's name. */
    @FXML
    private Label avatarInitialsLabel;

    /** Navigation button for the home view. */
    @FXML
    private Button homeButton;

    /** Navigation button for the budget and nutrition view. */
    @FXML
    private Button budgetButton;

    /** Navigation button for the profile and preferences view. */
    @FXML
    private Button profileButton;

    /** Navigation button for the user guide view. */
    @FXML
    private Button userGuideButton;

    /** Vector icon associated with the home navigation button. */
    @FXML
    private SVGPath homeIcon;

    /** Vector icon associated with the budget navigation button. */
    @FXML
    private SVGPath budgetIcon;

    /** Vector icon associated with the profile navigation button. */
    @FXML
    private SVGPath profileIcon;

    /** Vector icon associated with the user guide navigation button. */
    @FXML
    private SVGPath userGuideIcon;

    /** Button that clears the active session and returns to the login screen. */
    @FXML
    private Button logoutButton;

    /** Container pane where the active sub-view node is mounted. */
    @FXML
    private StackPane contentPane;

    /** Cache mapping FXML resource paths to previously loaded root Parent nodes. */
    private final Map<String, Parent> viewCache = new HashMap<>();

    /**
     * Initializes the sidebar with the given user, resets cached views and sub-controllers,
     * preloads the budget view, and navigates to the home view.
     *
     * @param user the authenticated User for the current session
     */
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

    /**
     * Loads and initializes the budget view in advance so its controller and data
     * are available when synchronizing with the home view.
     */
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

    /**
     * Updates the displayed username and avatar initials for the provided user and
     * propagates updated user/controller state to active sub-controllers.
     *
     * @param updatedUser the updated User instance; if null, no changes are applied
     */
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

    /**
     * Extracts up to two uppercase initials from a user name for the avatar badge.
     *
     * @param name the raw user name string
     * @return two uppercase initials, or "MM" if the name is null or blank
     */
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

    /**
     * Handles clicks on the home navigation button.
     */
    @FXML
    private void onHomeButtonClick() {
        navigateToHome();
    }

    /**
     * Handles clicks on the budget and nutrition navigation button.
     */
    @FXML
    private void onBudgetAndNutritionButtonClick() {
        navigateToBudget();
    }

    /**
     * Handles clicks on the profile and preferences navigation button.
     */
    @FXML
    private void onProfileAndPreferencesButtonClick() {
        navigateToProfile();
    }

    /**
     * Handles clicks on the user guide navigation button.
     */
    @FXML
    private void onUserGuideButtonClick() {
        navigateToUserGuide();
    }

    /**
     * Navigates to and displays the home view.
     */
    public void navigateToHome() {
        loadView(HOME_VIEW);
    }

    /**
     * Navigates to and displays the budget and nutrition view.
     */
    public void navigateToBudget() {
        loadView(BUDGET_NUTRITION_VIEW);
    }

    /**
     * Navigates to and displays the profile and preferences view.
     */
    public void navigateToProfile() {
        loadView(PROFILE_VIEW);
    }

    /**
     * Navigates to and displays the user guide view.
     */
    public void navigateToUserGuide() {
        loadView(USER_GUIDE_VIEW);
    }

    /**
     * Clears the current user session, clears cached views, and switches the scene root
     * back to the login view.
     */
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

    /**
     * Updates CSS style classes and icon stroke colors across all navigation buttons
     * based on which view is currently active.
     *
     * @param fxmlPath the classpath FXML path of the currently displayed view
     */
    private void updateActiveNav(String fxmlPath) {
        setNavState(homeButton, homeIcon, HOME_VIEW.equals(fxmlPath));
        setNavState(budgetButton, budgetIcon, BUDGET_NUTRITION_VIEW.equals(fxmlPath));
        setNavState(profileButton, profileIcon, PROFILE_VIEW.equals(fxmlPath));
        setNavState(userGuideButton, userGuideIcon, USER_GUIDE_VIEW.equals(fxmlPath));
    }

    /**
     * Applies active or inactive styling to a single navigation button and its icon.
     *
     * @param btn    the navigation Button to update; ignored if null
     * @param icon   the associated SVGPath icon to recolor; may be null
     * @param active true if this navigation item corresponds to the active view
     */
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

    /**
     * Retrieves a cached view or loads it from FXML if not yet cached, wires up its
     * sub-controller dependencies, mounts it into contentPane, and updates
     * the active navigation state.
     *
     * @param fxmlPath the classpath FXML path of the view to load
     */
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