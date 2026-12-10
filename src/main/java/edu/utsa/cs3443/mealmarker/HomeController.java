package edu.utsa.cs3443.mealmarker;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import model.Budget;
import model.Meal;

import java.io.InputStream;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for the Meal Marker Home page.
 *
 * Shows the date, remaining weekly budget, and daily nutrition totals.
 * Also lets users log and remove meals that they selected in their
 * weekly plan and provides shortcuts to other pages.
 * @author Kaden Zinnell
 */
public class HomeController {

    /** Shows the full current date in the page header. */
    @FXML
    private Label dateLabel;

    /** Shows an abbreviated date above the daily meals. */
    @FXML
    private Label shortDateLabel;

    /** Displays the total calories logged for today. */
    @FXML
    private Label caloriesLabel;

    /** Displays the total protein logged for today. */
    @FXML
    private Label proteinLabel;

    /** Displays the remaining amount of the weekly budget. */
    @FXML
    private Label weeklyBudgetLabel;

    /** Shows how much of the weekly budget has been used. */
    @FXML
    private Label weeklyBudgetSubLabel;

    /** Lists the meals the user has logged for today. */
    @FXML
    private ListView<String> todaysMealsListView;

    /** Contains the popup for logging a meal. */
    @FXML
    private StackPane addMealOverlay;

    /** Explains what the user can choose in the Add Meal popup. */
    @FXML
    private Label addMealSubtitleLabel;

    /** Holds the Add Meal form when meals are available. */
    @FXML
    private VBox addMealFormBox;

    /** Holds the message shown when no meals are available. */
    @FXML
    private VBox addMealEmptyBox;

    /** Displays the title of the empty-state message. */
    @FXML
    private Label addMealEmptyTitleLabel;

    /** Explains how to add or find available weekly meals. */
    @FXML
    private Label addMealEmptyBodyLabel;

    /** Lets the user choose breakfast, lunch, dinner, or snack. */
    @FXML
    private ComboBox<String> addMealSlotCombo;

    /** Lets the user pick a meal from the weekly plan. */
    @FXML
    private ComboBox<Meal> addMealPickerCombo;

    /** Displays the selected meal name in the popup. */
    @FXML
    private Label addMealPreviewTitle;

    /** Displays the selected meal price and nutrition. */
    @FXML
    private Label addMealPreviewDetails;

    /** Confirms the meal selected in the popup. */
    @FXML
    private Button addMealConfirmButton;

    /** Takes the user to Budget and Nutrition if needed. */
    @FXML
    private Button addMealGoToBudgetButton;

    /** Provides navigation to other pages. */
    private SideBarController sideBarController;
    /** Provides the weekly meal plan and budget values. */
    private BudgetController budgetController;
    /** Running total of calories logged for today. */
    private int totalCalories = 0;
    /** Running total of protein logged for today. */
    private double totalProtein = 0;
    /** Calorie values kept in the same order as the daily meal list. */
    private final List<Integer> loggedCalories = new ArrayList<>();
    /** Protein values kept in the same order as the daily meal list. */
    private final List<Double> loggedProtein = new ArrayList<>();
    /** Meal objects kept in the same order as the daily meal list. */
    private final List<Meal> loggedMeals = new ArrayList<>();
    /** Meal categories kept in the same order as the daily meal list. */
    private final List<String> loggedSlots = new ArrayList<>();
    /** Images associated with each meal category. */
    private final Map<String, Image> mealImageCache = new HashMap<>();

    /**
     * Connects this page to the sidebar for navigation.
     *
     * @param sideBarController the controller managing page navigation
     */
    public void setSideBarController(SideBarController sideBarController) {
        this.sideBarController = sideBarController;
    }

    /**
     * Connects this page to the current weekly budget and meal plan.
     *
     * @param budgetController the controller managing the budget and selected meals
     */
    public void setBudgetController(BudgetController budgetController) {
        this.budgetController = budgetController;
    }

    /**
     * Sets up the homepage after its FXML file is loaded.
     * Initializes the date, default totals, meal images, and daily meal list.
     */
    @FXML
    private void initialize() {
        LocalDate today = LocalDate.now();
        dateLabel.setText(today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")));
        if (shortDateLabel != null) {
            shortDateLabel.setText(today.format(DateTimeFormatter.ofPattern("EEE, MMM d")));
        }

        caloriesLabel.setText("0 kcal");
        proteinLabel.setText("0 g");
        weeklyBudgetLabel.setText("$0.00");

        preloadMealImages();
        setupAddMealModalControls();

        todaysMealsListView.setPlaceholder(
                new Label("No meals logged for today yet. Add meals in Budget & Nutrition, then click '+ Add Meal'."));
        todaysMealsListView.setCellFactory(list -> new ListCell<String>() {
            {
                selectedProperty().addListener((obs, oldValue, newValue) -> updateSelectionStyle());
            }

            /** Changes a meal card's appearance when it is selected. */
            private void updateSelectionStyle() {
                if (isEmpty() || getItem() == null) {
                    setStyle("-fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 4;");
                    return;
                }
                if (isSelected()) {
                    setStyle(
                            "-fx-background-color: #FFF4EE;" +
                                    "-fx-background-radius: 10;" +
                                    "-fx-border-color: #F15A22;" +
                                    "-fx-border-radius: 10;" +
                                    "-fx-border-width: 1.5;" +
                                    "-fx-padding: 8;"
                    );
                } else {
                    setStyle(
                            "-fx-background-color: #FFFFFF;" +
                                    "-fx-background-radius: 10;" +
                                    "-fx-border-color: #D5CFC8;" +
                                    "-fx-border-radius: 10;" +
                                    "-fx-border-width: 1;" +
                                    "-fx-padding: 8;"
                    );
                }
            }

            /**
             * Builds the text and thumbnail shown in each daily meal row.
             *
             * @param meal the formatted meal description for this row
             * @param empty whether this list cell has an item
             */
            @Override
            protected void updateItem(String meal, boolean empty) {
                super.updateItem(meal, empty);

                if (empty || meal == null) {
                    setGraphic(null);
                    setText(null);
                    updateSelectionStyle();
                    return;
                }

                String[] sections = meal.split(" \\| ", 2);
                String[] parts = sections[0].split(" - ", 2);

                String category = parts[0];
                String name = parts.length > 1 ? parts[1] : "";

                Label categoryLabel = new Label(category);
                categoryLabel.setStyle("-fx-text-fill: #F15A22; -fx-font-size: 10px; -fx-font-weight: bold;");

                Label nameLabel = new Label(name);
                nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #032044;");

                String details = sections.length > 1 ? sections[1] : "";

                Label detailsLabel = new Label(details);
                detailsLabel.setStyle("-fx-text-fill: #586578; -fx-font-size: 11px;");

                VBox information = new VBox(4, categoryLabel, nameLabel, detailsLabel);
                information.setAlignment(Pos.CENTER_LEFT);

                HBox card = new HBox(12);
                card.setAlignment(Pos.CENTER_LEFT);

                Image thumb = mealImageCache.getOrDefault(category, mealImageCache.get("SNACK"));
                if (thumb != null) {
                    ImageView iv = new ImageView(thumb);
                    iv.setFitWidth(72);
                    iv.setFitHeight(76);
                    iv.setPreserveRatio(false);
                    Rectangle clip = new Rectangle(72, 76);
                    clip.setArcWidth(14);
                    clip.setArcHeight(14);
                    iv.setClip(clip);
                    card.getChildren().add(iv);
                } else {
                    StackPane iconBox = new StackPane();
                    iconBox.setPrefSize(72, 76);
                    iconBox.setStyle("-fx-background-color: #FDF3EE; -fx-background-radius: 8;");
                    SVGPath utensil = new SVGPath();
                    utensil.setContent("M2.5 1.666V7.4998C2.5 8.41654 3.25 9.1666 4.16667 9.1666H5.83333M5.83333 9.1666H7.5C7.94203 9.1666 8.36595 8.99099 8.67851 8.6784C8.99107 8.36582 9.16667 7.94186 9.16667 7.4998V1.666M5.83333 9.1666V1.666M5.83333 9.1666V18.334M17.5 12.5002V1.666C16.3949 1.666 15.3351 2.10502 14.5537 2.88649C13.7723 3.66795 13.3333 4.72784 13.3333 5.833V10.8334C13.3333 11.7501 14.0833 12.5002 15 12.5002H17.5ZM17.5 12.5002V18.334");
                    utensil.setFill(Color.TRANSPARENT);
                    utensil.setStroke(Color.web("#F15A22"));
                    utensil.setStrokeWidth(1.7);
                    iconBox.getChildren().add(utensil);
                    card.getChildren().add(iconBox);
                }

                card.getChildren().add(information);

                setGraphic(card);
                setText(null);
                setPrefWidth(320);
                updateSelectionStyle();
            }
        });
    }

    /**
     * Sets up the meal category and weekly meal dropdowns in Add Meal.
     */
    private void setupAddMealModalControls() {
        if (addMealSlotCombo != null) {
            addMealSlotCombo.getItems().setAll("BREAKFAST", "LUNCH", "DINNER", "SNACK");
            addMealSlotCombo.setValue("BREAKFAST");
        }

        if (addMealPickerCombo != null) {
            addMealPickerCombo.setCellFactory(lv -> new ListCell<>() {
                /**
                 * Displays a meal's restaurant, price, and nutrition in the dropdown.
                 *
                 * @param item the meal shown in this cell
                 * @param empty whether this cell is empty
                 */
                @Override
                protected void updateItem(Meal item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        String rest = (item.getRestaurantName() != null && !item.getRestaurantName().isBlank())
                                ? item.getRestaurantName() + " — " : "";
                        double p = budgetController != null ? budgetController.resolveMealPrice(item) : 0.0;
                        int cal = item.getCalories() != null ? item.getCalories() : 0;
                        double prot = item.getProtein() != null ? item.getProtein() : 0.0;
                        setText(String.format("%s%s ($%.2f · %d kcal · %s g)",
                                rest, item.getName(), p, cal, new DecimalFormat("0.##").format(prot)));
                    }
                }
            });
            addMealPickerCombo.setButtonCell(new ListCell<>() {
                /**
                 * Displays the selected meal name in the closed dropdown.
                 *
                 * @param item the selected meal
                 * @param empty whether the button cell is empty
                 */
                @Override
                protected void updateItem(Meal item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Select a meal from your weekly plan...");
                    } else {
                        String rest = (item.getRestaurantName() != null && !item.getRestaurantName().isBlank())
                                ? item.getRestaurantName() + " — " : "";
                        setText(rest + item.getName());
                    }
                }
            });
            addMealPickerCombo.valueProperty().addListener((obs, oldVal, newVal) -> updateAddMealPreview(newVal));
        }
    }

    /**
     * Updates the preview when a different weekly meal is selected.
     *
     * @param m the selected meal, or null if nothing is selected
     */
    private void updateAddMealPreview(Meal m) {
        if (addMealPreviewTitle == null || addMealPreviewDetails == null) {
            return;
        }
        if (m == null) {
            addMealPreviewTitle.setText("No meal selected");
            addMealPreviewDetails.setText("");
            return;
        }
        String rest = (m.getRestaurantName() != null && !m.getRestaurantName().isBlank())
                ? m.getRestaurantName() + " — " : "";
        addMealPreviewTitle.setText(rest + (m.getName() != null ? m.getName() : "Meal"));
        double p = budgetController != null ? budgetController.resolveMealPrice(m) : 0.0;
        int cal = m.getCalories() != null ? m.getCalories() : 0;
        double prot = m.getProtein() != null ? m.getProtein() : 0.0;
        addMealPreviewDetails.setText(String.format("$%.2f  ·  %d kcal  ·  %s g protein",
                p, cal, new DecimalFormat("0.##").format(prot)));
    }

    /**
     * Finds the next available meal category, checking breakfast, lunch,
     * and dinner before choosing snack.
     *
     * @return the next default meal category
     */
    public String getNextDefaultMealSlot() {
        if (!loggedSlots.contains("BREAKFAST")) {
            return "BREAKFAST";
        }
        if (!loggedSlots.contains("LUNCH")) {
            return "LUNCH";
        }
        if (!loggedSlots.contains("DINNER")) {
            return "DINNER";
        }
        return "SNACK";
    }

    /**
     * Reads the current weekly spending from BudgetController and updates
     * the homepage budget card.
     */
    public void syncFromBudgetController() {
        if (budgetController == null) {
            return;
        }
        Budget budget = budgetController.getBudget();
        if (budget != null) {
            setBudgetSummary(budget.getRemainingBudget(), budget.getSpentAmount(), budget.getWeeklyLimit());
        }
    }

    /**
     * Logs a selected weekly meal under Today's Meals and updates the daily
     * calorie and protein totals.
     *
     * @param mealSlot breakfast, lunch, dinner, or snack
     * @param meal the meal being logged from the weekly plan
     */
    public void addDailyMeal(String mealSlot, Meal meal) {
        if (meal == null) {
            return;
        }
        String slot = (mealSlot != null && !mealSlot.isBlank()) ? mealSlot.trim().toUpperCase() : getNextDefaultMealSlot();
        if (budgetController != null && !budgetController.assignMealSlot(meal, slot)) {
            return;
        }
        String name = meal.getName() != null ? meal.getName() : "Meal";
        double mealPrice = budgetController != null ? budgetController.resolveMealPrice(meal)
                : (meal.getPrice() != null ? meal.getPrice() : 0.0);
        int mealCalories = meal.getCalories() != null ? meal.getCalories() : 0;
        double mealProtein = meal.getProtein() != null ? meal.getProtein() : 0.0;

        String details = String.format("$%.2f · %d kcal · %s g protein",
                mealPrice, mealCalories, new DecimalFormat("0.##").format(mealProtein));
        String newMeal = slot + " - " + name + " | " + details;

        todaysMealsListView.getItems().add(newMeal);
        loggedCalories.add(mealCalories);
        loggedProtein.add(mealProtein);
        loggedMeals.add(meal);
        loggedSlots.add(slot);

        totalCalories += mealCalories;
        totalProtein += mealProtein;

        updateDailyTotalsLabels();
    }

    /**
     * Removes any daily entries linked to a meal removed from the weekly plan.
     * Recalculates the displayed daily nutrition totals afterward.
     *
     * @param meal the weekly meal that was removed
     */
    public void removeMealFromToday(Meal meal) {
        if (meal == null) {
            return;
        }
        for (int i = loggedMeals.size() - 1; i >= 0; i--) {
            if (loggedMeals.get(i) == meal) {
                totalCalories -= loggedCalories.remove(i);
                totalProtein -= loggedProtein.remove(i);
                loggedMeals.remove(i);
                loggedSlots.remove(i);
                todaysMealsListView.getItems().remove(i);
            }
        }
        if (totalCalories < 0) totalCalories = 0;
        if (totalProtein < 0) totalProtein = 0;
        updateDailyTotalsLabels();
    }

    /** Refreshes the calorie and protein cards using the current totals. */
    private void updateDailyTotalsLabels() {
        caloriesLabel.setText(totalCalories == 0 ? "0 kcal" : String.format("%,d kcal", totalCalories));
        proteinLabel.setText(new DecimalFormat("0.##").format(totalProtein) + " g");
    }

    /** Loads the images used for breakfast, lunch, dinner, and snack cards. */
    private void preloadMealImages() {
        loadMealImage("BREAKFAST", "/images/meal-breakfast.png");
        loadMealImage("LUNCH", "/images/meal-lunch.png");
        loadMealImage("DINNER", "/images/meal-dinner.png");
        loadMealImage("SNACK", "/images/meal-snack.png");
    }

    /**
     * Attempts to load an image resource for a meal category.
     * If the file is unavailable, the meal card uses its icon instead.
     *
     * @param category the meal category the image belongs to
     * @param path the image path within the application resources
     */
    private void loadMealImage(String category, String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) {
                mealImageCache.put(category, new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    /** Opens the User Guide from the homepage shortcut. */
    @FXML
    private void onBrowseGuideAction() {
        if (sideBarController != null) {
            sideBarController.navigateToUserGuide();
        }
    }

    /** Opens the Budget and Nutrition page from the homepage shortcut. */
    @FXML
    private void onViewBudgetAction() {
        if (sideBarController != null) {
            sideBarController.navigateToBudget();
        }
    }

    /** Opens the Profile and Preferences page from the homepage shortcut. */
    @FXML
    private void onEditPreferencesAction() {
        if (sideBarController != null) {
            sideBarController.navigateToProfile();
        }
    }

    /**
     * Opens the Add Meal popup and lists meals that have not been logged today.
     * Displays instructions instead if no weekly meals are available.
     */
    @FXML
    private void handleAddMeal() {
        List<Meal> allSelectedWeekly = budgetController != null ? budgetController.getSelectedMeals() : List.of();
        List<Meal> unassignedMeals = budgetController != null ? budgetController.getUnassignedSelectedMeals() : List.of();
        boolean hasAvailableMeals = !unassignedMeals.isEmpty();

        if (addMealSlotCombo != null) {
            addMealSlotCombo.setValue(getNextDefaultMealSlot());
        }

        if (hasAvailableMeals && addMealPickerCombo != null) {
            addMealPickerCombo.setItems(FXCollections.observableArrayList(unassignedMeals));
            addMealPickerCombo.getSelectionModel().selectFirst();
            updateAddMealPreview(addMealPickerCombo.getValue());
        }

        if (addMealFormBox != null) {
            addMealFormBox.setVisible(hasAvailableMeals);
            addMealFormBox.setManaged(hasAvailableMeals);
        }
        if (addMealEmptyBox != null) {
            addMealEmptyBox.setVisible(!hasAvailableMeals);
            addMealEmptyBox.setManaged(!hasAvailableMeals);
        }
        if (!hasAvailableMeals && addMealEmptyTitleLabel != null && addMealEmptyBodyLabel != null) {
            if (allSelectedWeekly.isEmpty()) {
                addMealEmptyTitleLabel.setText("No weekly meals selected yet");
                addMealEmptyBodyLabel.setText(
                        "Go to Budget & Nutrition to select meals for your weekly plan first, then log them here for today.");
            } else {
                addMealEmptyTitleLabel.setText("All weekly meals are already assigned");
                addMealEmptyBodyLabel.setText(
                        "Every meal in your weekly plan is already assigned to a meal time today. Remove one from Today's Meals to reassign it, or add more in Budget & Nutrition.");
            }
        }
        if (addMealConfirmButton != null) {
            addMealConfirmButton.setVisible(hasAvailableMeals);
            addMealConfirmButton.setManaged(hasAvailableMeals);
        }
        if (addMealGoToBudgetButton != null) {
            addMealGoToBudgetButton.setVisible(!hasAvailableMeals);
            addMealGoToBudgetButton.setManaged(!hasAvailableMeals);
        }
        if (addMealSubtitleLabel != null) {
            addMealSubtitleLabel.setText(hasAvailableMeals
                    ? "Choose an unassigned meal from your weekly plan for today."
                    : "No unassigned weekly meals available.");
        }
        if (addMealOverlay != null) {
            addMealOverlay.setVisible(true);
        }
    }

    /** Logs the chosen meal and closes the Add Meal popup. */
    @FXML
    private void onConfirmAddMealModal() {
        Meal picked = addMealPickerCombo != null ? addMealPickerCombo.getValue() : null;
        if (picked != null) {
            String slot = addMealSlotCombo != null ? addMealSlotCombo.getValue() : getNextDefaultMealSlot();
            addDailyMeal(slot, picked);
        }
        if (addMealOverlay != null) {
            addMealOverlay.setVisible(false);
        }
    }

    /** Closes the Add Meal popup without logging a meal. */
    @FXML
    private void onCancelAddMealModal() {
        if (addMealOverlay != null) {
            addMealOverlay.setVisible(false);
        }
    }

    /** Closes the popup and opens the Budget and Nutrition page. */
    @FXML
    private void onGoToBudgetFromModal() {
        if (addMealOverlay != null) {
            addMealOverlay.setVisible(false);
        }
        onViewBudgetAction();
    }

    /**
     * Confirms removal of a daily meal, updates daily nutrition totals,
     * and unassigns its meal category from the weekly plan.
     */
    @FXML
    private void handleRemoveMeal() {
        if (todaysMealsListView.getItems().isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "There are no meals logged for today.").showAndWait();
            return;
        }

        int index = todaysMealsListView.getSelectionModel().getSelectedIndex();
        if (index == -1) {
            index = 0;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to remove this meal from today?");
        confirmation.setTitle("Remove Meal");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        totalCalories -= loggedCalories.remove(index);
        totalProtein -= loggedProtein.remove(index);
        Meal removedMeal = loggedMeals.remove(index);
        String removedSlot = loggedSlots.remove(index);
        todaysMealsListView.getItems().remove(index);

        if (budgetController != null && removedMeal != null) {
            boolean stillHasSlot = false;
            for (int i = 0; i < loggedMeals.size(); i++) {
                if (loggedMeals.get(i) == removedMeal && removedSlot.equals(loggedSlots.get(i))) {
                    stillHasSlot = true;
                    break;
                }
            }
            if (!stillHasSlot) {
                budgetController.unassignMealSlot(removedMeal, removedSlot);
            }
        }

        updateDailyTotalsLabels();
    }

    /**
     * Updates the remaining budget figure shown on the homepage.
     *
     * @param amount the remaining weekly budget in dollars
     */
    public void setRemainingBudget(double amount) {
        weeklyBudgetLabel.setText(String.format("$%.2f", amount));
    }

    /**
     * Updates both the remaining budget and weekly spending summary.
     *
     * @param remaining budget amount left in dollars
     * @param spent amount spent this week in dollars
     * @param limit total weekly budget in dollars
     */
    public void setBudgetSummary(double remaining, double spent, double limit) {
        weeklyBudgetLabel.setText(String.format("$%.2f", remaining));
        if (weeklyBudgetSubLabel != null) {
            weeklyBudgetSubLabel.setText(String.format("$%.2f of $%.2f used this week", spent, limit));
        }
    }
}
