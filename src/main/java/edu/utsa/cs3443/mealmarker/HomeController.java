package edu.utsa.cs3443.mealmarker;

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
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.paint.Color;
import javafx.scene.layout.StackPane;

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
    private int totalCalories = 0;
    private double totalProtein = 0;
    private final List<Integer> loggedCalories = new ArrayList<>();
    private final List<Double> loggedProtein = new ArrayList<>();
    private final Map<String, Image> mealImageCache = new HashMap<>();

    public void setSideBarController(SideBarController sideBarController) {
        this.sideBarController = sideBarController;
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

        todaysMealsListView.setPlaceholder(new Label("No meals added yet. Click '+ Add Meal' to log a meal."));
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
                            "-fx-border-color: #E3E8EE;" +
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
                nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #182C43;");

                String details = sections.length > 1 ? sections[1] :
                        switch (category) {
                            case "BREAKFAST" -> "$4.50 · 450 kcal · 20g protein";
                            case "LUNCH" -> "$6.75 · 650 kcal · 45g protein";
                            case "DINNER" -> "$5.25 · 600 kcal · 25g protein";
                            default -> "";
                        };

                Label detailsLabel = new Label(details);
                detailsLabel.setStyle("-fx-text-fill: #748091; -fx-font-size: 11px;");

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
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Meal");
        dialog.setHeaderText("Enter your meal information");

        ComboBox<String> mealType = new ComboBox<>();
        mealType.getItems().addAll("BREAKFAST", "LUNCH", "DINNER", "SNACK");
        mealType.setValue("LUNCH");

        TextField mealName = new TextField();
        mealName.setPromptText("Chicken Sandwich");

        TextField price = new TextField();
        price.setPromptText("6.50");

        TextField calories = new TextField();
        calories.setPromptText("420");

        TextField protein = new TextField();
        protein.setPromptText("29");

        VBox form = new VBox(10,
                new Label("Meal Type"), mealType,
                new Label("Meal Name"), mealName,
                new Label("Price ($)"), price,
                new Label("Calories"), calories,
                new Label("Protein (g)"), protein
        );
        form.setPadding(new Insets(15));
        dialog.getDialogPane().setContent(form);

        ButtonType saveButton = new ButtonType("Save Meal", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);

        if (result == saveButton) {
            String name = mealName.getText().trim();
            if (name.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter a meal name.").showAndWait();
                return;
            }

            String enteredPrice = price.getText().trim();
            String enteredCalories = calories.getText().trim();
            String enteredProtein = protein.getText().trim();

            int mealCalories = 0;
            double mealProtein = 0;

            try {
                if (!enteredCalories.isEmpty()) {
                    mealCalories = Integer.parseInt(enteredCalories);
                }
                if (!enteredProtein.isEmpty()) {
                    mealProtein = Double.parseDouble(enteredProtein);
                }
                if (!enteredPrice.isEmpty()) {
                    double mealPrice = Double.parseDouble(enteredPrice);
                    if (!Double.isFinite(mealPrice) || mealPrice < 0) {
                        throw new NumberFormatException();
                    }
                }
                if (mealCalories < 0 || !Double.isFinite(mealProtein) || mealProtein < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.WARNING, "Please enter valid, non-negative numbers.").showAndWait();
                return;
            }

            String details =
                    (enteredPrice.isEmpty() ? "Price unavailable" : "$" + enteredPrice)
                            + " · " +
                            (enteredCalories.isEmpty() ? "Calories unavailable" : enteredCalories + " kcal")
                            + " · " +
                            (enteredProtein.isEmpty() ? "Protein unavailable" : enteredProtein + " g protein");

            String newMeal = mealType.getValue() + " - " + name + " | " + details;

            todaysMealsListView.getItems().add(newMeal);
            loggedCalories.add(mealCalories);
            loggedProtein.add(mealProtein);

            totalCalories += mealCalories;
            totalProtein += mealProtein;

            caloriesLabel.setText(String.format("%,d", totalCalories));
            proteinLabel.setText(new DecimalFormat("0.##").format(totalProtein) + " g");
        }
    }

    @FXML
    private void handleRemoveMeal() {
        int index = todaysMealsListView.getSelectionModel().getSelectedIndex();

        if (index == -1) {
            new Alert(Alert.AlertType.INFORMATION, "Please select a meal first.").showAndWait();
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to remove this meal?");
        confirmation.setTitle("Remove Meal");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        totalCalories -= loggedCalories.remove(index);
        totalProtein -= loggedProtein.remove(index);
        todaysMealsListView.getItems().remove(index);

        caloriesLabel.setText(totalCalories == 0 ? "0 kcal" : String.format("%,d", totalCalories));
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
