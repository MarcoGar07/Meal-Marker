
package edu.utsa.cs3443.mealmarker;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Alert;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class HomeController {

    @FXML
    private Label dateLabel;

    @FXML
    private Label caloriesLabel;

    @FXML
    private Label proteinLabel;

    @FXML
    private Label weeklyBudgetLabel;

    @FXML
    private ListView<String> todaysMealsListView;
    private int totalCalories = 0;
    private double totalProtein = 0;
    private final List<Integer> loggedCalories = new ArrayList<>();
    private final List<Double> loggedProtein = new ArrayList<>();

    @FXML
    private void initialize() {dateLabel.setText(
            LocalDate.now().format(
                    DateTimeFormatter.ofPattern("EEEE, MMMM d")
            )
    );

        caloriesLabel.setText("0 kcal");
        proteinLabel.setText("0 g");
        weeklyBudgetLabel.setText("$0.00");

        todaysMealsListView.setPlaceholder(
                new Label("No meals added yet.")
        );
                todaysMealsListView.setCellFactory(list -> new ListCell<String>() {

                    {
                        selectedProperty().addListener((obs, oldValue, newValue) -> {
                            updateSelectionStyle();
                        });
                    }

                    private void updateSelectionStyle() {
                        if (isSelected()) {
                            setStyle(
                                    "-fx-background-color: #FFF0E8;" +
                                            "-fx-border-color: #FF5124;" +
                                            "-fx-border-width: 2;" +
                                            "-fx-padding: 10;"
                            );
                        } else {
                            setStyle(
                                    "-fx-background-color: white;" +
                                            "-fx-border-color: transparent;" +
                                            "-fx-border-width: 2;" +
                                            "-fx-padding: 10;"
                            );
                        }
                    }

                    @Override
                    protected void updateItem(String meal, boolean empty) {
                        super.updateItem(meal, empty);

                        if (empty || meal == null) {
                            setGraphic(null);
                            setText(null);
                            return;
                        }

                        String[] sections = meal.split(" \\| ", 2);
                        String[] parts = sections[0].split(" - ", 2);

                        String category = parts[0];
                        String name = parts.length > 1 ? parts[1] : "";

                        Label categoryLabel = new Label(category);
                        categoryLabel.setStyle(
                                "-fx-text-fill: #FF5124; -fx-font-size: 12px;"
                        );

                        Label nameLabel = new Label(name);
                        nameLabel.setStyle(
                                "-fx-font-weight: bold; " +
                                        "-fx-font-size: 14px; " +
                                        "-fx-text-fill: #172B4D;"
                        );


                        String details = sections.length > 1 ? sections[1] :
                                switch (category) {
                                    case "BREAKFAST" -> "$4.50 · 450 kcal · 20g protein";
                                    case "LUNCH" -> "$6.75 · 650 kcal · 45g protein";
                                    case "DINNER" -> "$5.25 · 600 kcal · 25g protein";
                                    default -> "";
                                };


                        Label detailsLabel = new Label(details);
                        detailsLabel.setStyle(
                                "-fx-text-fill: #64748B; -fx-font-size: 11px;"
                        );

                        VBox information = new VBox(5);
                        information.getChildren().addAll(
                                categoryLabel, nameLabel, detailsLabel
                        );

                        HBox card = new HBox(12, information);
                        card.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                        setGraphic(card);
                        setText(null);
                        setPrefWidth(350);
                        updateSelectionStyle();
                    }
                });

    }
    @FXML
    private void handleAddMeal() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Meal");
        dialog.setHeaderText("Enter your meal information");

        ComboBox<String> mealType = new ComboBox<>();
        mealType.getItems().addAll(
                "BREAKFAST", "LUNCH", "DINNER", "SNACK"
        );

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

        ButtonType saveButton = new ButtonType(
                "Save Meal", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL
        );



        ButtonType result = dialog.showAndWait().orElse(ButtonType.CANCEL);

        if (result == saveButton) {

            String name = mealName.getText().trim();

            if (name.isEmpty()) {
                new Alert(Alert.AlertType.WARNING,
                        "Please enter a meal name.").showAndWait();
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

                if (mealCalories < 0 || !Double.isFinite(mealProtein)
                        || mealProtein < 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException e) {
                new Alert(Alert.AlertType.WARNING,
                        "Please enter valid, non-negative numbers.").showAndWait();
                return;
            }

            String details =
                    (enteredPrice.isEmpty() ? "Price unavailable" : "$" + enteredPrice)
                            + " · " +
                            (enteredCalories.isEmpty() ? "Calories unavailable" : enteredCalories + " kcal")
                            + " · " +
                            (enteredProtein.isEmpty() ? "Protein unavailable" : enteredProtein + "g protein");

            String newMeal = mealType.getValue() + " - " + name + " | " + details;

            todaysMealsListView.getItems().add(newMeal);
            loggedCalories.add(mealCalories);
            loggedProtein.add(mealProtein);


            totalCalories += mealCalories;
            totalProtein += mealProtein;

            caloriesLabel.setText(totalCalories + " kcal");

            proteinLabel.setText(
                    new java.text.DecimalFormat("0.##").format(totalProtein) + " g"
            );

        }

    }
    @FXML
    private void handleRemoveMeal() {

        int index = todaysMealsListView.getSelectionModel()
                .getSelectedIndex();

        if (index == -1) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Please select a meal first.").showAndWait();
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Are you sure you want to remove this meal?"
        );

        confirmation.setTitle("Remove Meal");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }


        totalCalories -= loggedCalories.remove(index);
        totalProtein -= loggedProtein.remove(index);

        todaysMealsListView.getItems().remove(index);

        caloriesLabel.setText(totalCalories + " kcal");

        proteinLabel.setText(
                new java.text.DecimalFormat("0.##")
                        .format(totalProtein) + " g"
        );
    }

    public void setRemainingBudget(double amount) {
        weeklyBudgetLabel.setText(String.format("$%.2f", amount));
    }

}
