package edu.utsa.cs3443.mealmarker;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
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

public class HomeController {

    @FXML
    private Label dateLabel;

    @FXML
    private Label shortDateLabel;

    @FXML
    private Label caloriesLabel;

    @FXML
    private Label proteinLabel;

    @FXML
    private Label weeklyBudgetLabel;

    @FXML
    private Label weeklyBudgetSubLabel;

    @FXML
    private ListView<String> todaysMealsListView;

    private SideBarController sideBarController;
    private BudgetController budgetController;
    private int totalCalories = 0;
    private double totalProtein = 0;
    private final List<Integer> loggedCalories = new ArrayList<>();
    private final List<Double> loggedProtein = new ArrayList<>();
    private final List<Meal> loggedMeals = new ArrayList<>();
    private final List<String> loggedSlots = new ArrayList<>();
    private final Map<String, Image> mealImageCache = new HashMap<>();

    public void setSideBarController(SideBarController sideBarController) {
        this.sideBarController = sideBarController;
    }

    public void setBudgetController(BudgetController budgetController) {
        this.budgetController = budgetController;
    }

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

        todaysMealsListView.setPlaceholder(
                new Label("No meals logged for today yet. Add meals in Budget & Nutrition, then click '+ Add Meal'."));
        todaysMealsListView.setCellFactory(list -> new ListCell<String>() {
            {
                selectedProperty().addListener((obs, oldValue, newValue) -> updateSelectionStyle());
            }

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

                Image thumb = mealImageCache.get(category);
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
     * Updates the Home Remaining Food Budget card from BudgetController's weekly budget.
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
     * Logs a meal from the user's weekly selected plan into Today's Meals and
     * updates today's calorie and protein KPI cards.
     */
    public void addDailyMeal(String mealSlot, Meal meal) {
        if (meal == null) {
            return;
        }
        String slot = (mealSlot != null && !mealSlot.isBlank()) ? mealSlot.trim().toUpperCase() : "LUNCH";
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

        if (budgetController != null) {
            budgetController.assignMealSlot(meal, slot);
        }

        totalCalories += mealCalories;
        totalProtein += mealProtein;

        caloriesLabel.setText(totalCalories == 0 ? "0 kcal" : String.format("%,d kcal", totalCalories));
        proteinLabel.setText(new DecimalFormat("0.##").format(totalProtein) + " g");
    }

    private void preloadMealImages() {
        loadMealImage("BREAKFAST", "/images/meal-breakfast.png");
        loadMealImage("LUNCH", "/images/meal-lunch.png");
        loadMealImage("DINNER", "/images/meal-dinner.png");
    }

    private void loadMealImage(String category, String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) {
                mealImageCache.put(category, new Image(is));
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    private void onBrowseGuideAction() {
        if (sideBarController != null) {
            sideBarController.navigateToUserGuide();
        }
    }

    @FXML
    private void onViewBudgetAction() {
        if (sideBarController != null) {
            sideBarController.navigateToBudget();
        }
    }

    @FXML
    private void onEditPreferencesAction() {
        if (sideBarController != null) {
            sideBarController.navigateToProfile();
        }
    }

    @FXML
    private void handleAddMeal() {
        List<Meal> weeklyMeals = budgetController != null ? budgetController.getSelectedMeals() : List.of();
        if (weeklyMeals.isEmpty()) {
            Alert emptyAlert = new Alert(Alert.AlertType.INFORMATION);
            emptyAlert.setTitle("No Weekly Meals Selected");
            emptyAlert.setHeaderText(null);
            emptyAlert.setContentText("Please select meals for your weekly plan in Budget & Nutrition first.");
            emptyAlert.showAndWait();
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Meal");
        dialog.setHeaderText("Choose a meal from your weekly plan");

        ComboBox<String> mealType = new ComboBox<>();
        mealType.getItems().addAll("BREAKFAST", "LUNCH", "DINNER", "SNACK");
        mealType.setValue("LUNCH");
        mealType.setMaxWidth(Double.MAX_VALUE);

        ComboBox<Meal> weeklyMealCombo = new ComboBox<>();
        weeklyMealCombo.setMaxWidth(Double.MAX_VALUE);
        weeklyMealCombo.setItems(FXCollections.observableArrayList(weeklyMeals));
        weeklyMealCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Meal item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    String rest = (item.getRestaurantName() != null && !item.getRestaurantName().isBlank())
                            ? item.getRestaurantName() + " — " : "";
                    double p = budgetController.resolveMealPrice(item);
                    int cal = item.getCalories() != null ? item.getCalories() : 0;
                    double prot = item.getProtein() != null ? item.getProtein() : 0.0;
                    setText(String.format("%s%s ($%.2f · %d kcal · %s g protein)",
                            rest, item.getName(), p, cal, new DecimalFormat("0.##").format(prot)));
                }
            }
        });
        weeklyMealCombo.setButtonCell(new ListCell<>() {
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
        weeklyMealCombo.getSelectionModel().selectFirst();

        Label previewLabel = new Label();
        previewLabel.setStyle("-fx-text-fill: #586578; -fx-font-size: 12px;");
        previewLabel.setWrapText(true);
        Runnable updatePreview = () -> {
            Meal m = weeklyMealCombo.getValue();
            if (m != null) {
                double p = budgetController.resolveMealPrice(m);
                int cal = m.getCalories() != null ? m.getCalories() : 0;
                double prot = m.getProtein() != null ? m.getProtein() : 0.0;
                previewLabel.setText(String.format("Price: $%.2f  ·  Calories: %d kcal  ·  Protein: %s g",
                        p, cal, new DecimalFormat("0.##").format(prot)));
            } else {
                previewLabel.setText("");
            }
        };
        updatePreview.run();
        weeklyMealCombo.valueProperty().addListener((obs, oldVal, newVal) -> updatePreview.run());

        VBox form = new VBox(10,
                new Label("Meal Time"), mealType,
                new Label("Meal from Weekly Plan"), weeklyMealCombo,
                previewLabel
        );
        form.setPrefWidth(420);
        form.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(form);

        ButtonType saveButton = new ButtonType("Add to Today's Meals", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);

        if (result == saveButton) {
            Meal picked = weeklyMealCombo.getValue();
            if (picked == null) {
                new Alert(Alert.AlertType.WARNING, "Please select a meal from your weekly plan.").showAndWait();
                return;
            }
            addDailyMeal(mealType.getValue(), picked);
        }
    }

    @FXML
    private void handleRemoveMeal() {
        int index = todaysMealsListView.getSelectionModel().getSelectedIndex();

        if (index == -1) {
            new Alert(Alert.AlertType.INFORMATION, "Please select a meal first.").showAndWait();
            return;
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

        caloriesLabel.setText(totalCalories == 0 ? "0 kcal" : String.format("%,d kcal", totalCalories));
        proteinLabel.setText(new DecimalFormat("0.##").format(totalProtein) + " g");
    }

    public void setRemainingBudget(double amount) {
        weeklyBudgetLabel.setText(String.format("$%.2f", amount));
    }

    public void setBudgetSummary(double remaining, double spent, double limit) {
        weeklyBudgetLabel.setText(String.format("$%.2f", remaining));
        if (weeklyBudgetSubLabel != null) {
            weeklyBudgetSubLabel.setText(String.format("$%.2f of $%.2f used this week", spent, limit));
        }
    }
}
