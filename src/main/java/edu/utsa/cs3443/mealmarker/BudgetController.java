package edu.utsa.cs3443.mealmarker;

import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import model.Budget;
import model.Meal;
import model.User;

/**
 * BudgetController coordinates weekly expense tracking, meal selection, dietary
 * filtering, and macronutrient summaries.
 * @author Nathan Gibussa
 */
public class BudgetController {
    // Human recommended weekly upper limits (7 x FDA Daily Values & National Academies AMDR ceilings)
    private static final int WEEKLY_CALORIES_LIMIT = 2500 * 7;   // 17,500 kcal
    private static final double WEEKLY_PROTEIN_LIMIT = 175.0 * 7; // 1,225 g
    private static final double WEEKLY_CARBS_LIMIT = 325.0 * 7;   // 2,275 g
    private static final double WEEKLY_FAT_LIMIT = 78.0 * 7;      // 546 g
    private static final double WEEKLY_SUGAR_LIMIT = 50.0 * 7;    // 350 g

    private static final Pattern EGG_PATTERN = Pattern.compile("\\beggs?\\b");
    private static final Pattern PEANUT_PATTERN = Pattern.compile("\\bpeanuts?\\b");
    private static final Pattern SOY_NAME_PATTERN = Pattern.compile("\\b(soy|tofu|edamame|teriyaki|miso)\\b");
    private static final Pattern WHEAT_GLUTEN_NAME_PATTERN = Pattern.compile(
            "\\b(wheat|gluten|bread|bagel|bun|toast|muffin|croissant|cookie|cake|brownie|pasta|noodle|noodles|lo mein|chow mein|pizza|sandwich|wrap|burrito|tortilla|pancake|waffle|biscuit|tempura|quesadilla|pretzel|scone|sub|teriyaki)\\b");
    private static final Pattern FISH_NAME_PATTERN = Pattern.compile(
            "\\b(fish|salmon|tuna|tilapia|cod|catfish|mahi|anchovy)\\b");
    private static final Pattern SHELLFISH_PATTERN = Pattern.compile(
            "\\b(shellfish|crustacean|shrimp|crab|lobster|prawn|clam|mussel|oyster|scallop|calamari)\\b");
    private static final Pattern LAND_MEAT_PATTERN = Pattern.compile(
            "\\b(chicken|beef|pork|bacon|turkey|sausage|steak|ham|pepperoni|meatball|brisket|carnitas|barbacoa|chorizo|nuggets|wings|tender|blt|club)\\b");
    private static final Pattern SEAFOOD_PATTERN = Pattern.compile(
            "\\b(fish|salmon|tuna|tilapia|cod|catfish|mahi|anchovy|shrimp|crab|lobster|prawn|clam|mussel|oyster|scallop|calamari|shellfish)\\b");
    private static final Pattern DAIRY_EGG_NAME_PATTERN = Pattern.compile(
            "\\b(eggs?|cheese|milk|latte|cappuccino|macchiato|mocha|cream|butter|yogurt|whey|queso|alfredo|ranch|mayo)\\b");

    private User user;
    private Budget budget;

    private int totalCalories;
    private double totalProtein;
    private double totalCarbs;
    private double totalFat;
    private double totalSugar;

    private List<Meal> allMeals = new ArrayList<>();
    private ArrayList<Meal> selectableMeals = new ArrayList<>();
    private ArrayList<Meal> selectedMeals = new ArrayList<>();
    private final Map<Meal, String> mealSlots = new IdentityHashMap<>();
    private HomeController homeController;

    /**
     * Associates the Home controller so plan removals sync with Today's Meals.
     *
     * @param homeController the active {@link HomeController} instance
     */
    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    // FXML UI references
    @FXML
    private Label weeklyLimitLabel;

    @FXML
    private Label spentAmountLabel;

    @FXML
    private Label usedOfLimitLabel;

    @FXML
    private Label remainingBudgetLabel;

    @FXML
    private Label budgetStatusLabel;

    @FXML
    private ProgressBar budgetProgressBar;

    @FXML
    private Label nutritionDateLabel;

    @FXML
    private Label totalCaloriesLabel;

    @FXML
    private Label totalProteinLabel;

    @FXML
    private Label totalCarbsLabel;

    @FXML
    private Label totalFatLabel;

    @FXML
    private Label totalSugarLabel;

    @FXML
    private ProgressBar caloriesProgressBar;

    @FXML
    private ProgressBar proteinProgressBar;

    @FXML
    private ProgressBar carbsProgressBar;

    @FXML
    private ProgressBar fatProgressBar;

    @FXML
    private ProgressBar sugarProgressBar;

    @FXML
    private ListView<Meal> selectableMealsListView;

    @FXML
    private ListView<Meal> selectedMealsListView;

    /**
     * Initializes the controller, loads user data and meals from data/meals.csv,
     * and sets up initial budget and nutrition metrics.
     */
    @FXML
    private void initialize() {
        if (nutritionDateLabel != null) {
            LocalDate today = LocalDate.now();
            LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
            LocalDate weekEnd = weekStart.plusDays(6);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d");
            nutritionDateLabel.setText("Week of " + weekStart.format(fmt) + " – " + weekEnd.format(fmt));
        }

        // 1. Initialize user with baseline preferences and budget if not provided
        if (user == null) {
            ArrayList<String> initialPreferences = new ArrayList<>();
            user = new User("Runner", "abc1234", "runner@my.utsa.edu", "password", 75.0, initialPreferences);
        }

        // 2. Initialize Budget model
        double initialLimit = user.getBudget() > 0 ? user.getBudget() : 75.0;
        budget = new Budget(initialLimit);

        // 3. Setup readable cell format for meal list views
        setupSelectableMealCellFactory(selectableMealsListView);
        setupSelectedMealCellFactory(selectedMealsListView);

        // 4. Load meal dataset from data folder
        File mealsFile = new File("data/meals.csv");
        ArrayList<Meal> loadedMeals = new ArrayList<>();
        try {
            if (mealsFile.exists()) {
                List<Meal> meals = Meal.loadMeals(mealsFile);
                if (meals != null) {
                    for (Meal m : meals) {
                        if (m.getPrice() == null) {
                            if (m.getHistoricalPrice() != null) {
                                m.setPrice(m.getHistoricalPrice());
                            } else {
                                m.setPrice(5.99);
                            }
                        }
                        if (m.getCalories() == null)
                            m.setCalories(0);
                        if (m.getProtein() == null)
                            m.setProtein(0.0);
                        if (m.getCarbs() == null)
                            m.setCarbs(0.0);
                        if (m.getFat() == null)
                            m.setFat(0.0);
                        if (m.getSugar() == null)
                            m.setSugar(0.0);
                        loadedMeals.add(m);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Warning: Unable to load data/meals.csv - " + e.getMessage());
        }

        // Fallback sample items if dataset not found
        if (loadedMeals.isEmpty()) {
            loadedMeals.add(createSampleMeal("1", "Chick-fil-A Chicken Sandwich", "Chick-fil-A", 5.49, 420, 29.0, 41.0,
                    16.0, 6.0));
            loadedMeals.add(createSampleMeal("2", "Smoothie King Chicken Wrap", "Smoothie King", 6.49, 480, 32.0, 38.0,
                    18.0, 4.0));
            loadedMeals.add(
                    createSampleMeal("3", "Panda Express Bowl", "Panda Express", 7.80, 510, 24.0, 62.0, 19.0, 8.0));
            loadedMeals
                    .add(createSampleMeal("4", "Subway 6\" Turkey Breast", "Subway", 6.99, 280, 18.0, 40.0, 3.5, 5.0));
            loadedMeals.add(createSampleMeal("5", "Roadrunner Cafe Lunch Pass", "Roadrunner Cafe", 10.50, 650, 35.0,
                    70.0, 22.0, 12.0));
            loadedMeals.add(
                    createSampleMeal("6", "Chick-fil-A Grilled Wrap", "Chick-fil-A", 6.99, 660, 43.0, 32.0, 45.0, 3.0));
        }

        // 5. Populate selectable meals and apply user preference filtering
        this.allMeals = loadedMeals;
        this.selectableMeals = filterSelectableMeals(user.getPreferences());

        // 6. Populate ListViews
        refreshListViews();

        // 7. Compute initial daily nutrition and budget display
        calculateDailyNutrition();
        updateBudgetDisplay();
    }

    /**
     * Initializes the controller conforming to the UML
     */
    public void Initialize() {
        initialize();
    }

    /**
     * Configures the cell factory for the available campus meals {@link ListView},
     * rendering each meal's restaurant, name, price, calories, and protein.
     *
     * @param listView the selectable meals list view to configure
     */
    private void setupSelectableMealCellFactory(ListView<Meal> listView) {
        if (listView == null)
            return;
        listView.setCellFactory(lv -> new ListCell<Meal>() {
            {
                selectedProperty().addListener((obs, oldVal, newVal) -> updateStyle());
            }

            private void updateStyle() {
                if (isEmpty() || getItem() == null) {
                    setStyle("-fx-background-color: transparent;");
                } else if (isSelected()) {
                    setStyle("-fx-background-color: #FFF4EE; -fx-background-radius: 8; -fx-border-color: #F15A22; -fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 8 12 8 12;");
                } else {
                    setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: transparent; -fx-padding: 8 12 8 12;");
                }
            }

            @Override
            protected void updateItem(Meal meal, boolean empty) {
                super.updateItem(meal, empty);
                if (empty || meal == null) {
                    setText(null);
                    setGraphic(null);
                    updateStyle();
                    return;
                }

                String rest = (meal.getRestaurantName() != null && !meal.getRestaurantName().isBlank())
                        ? meal.getRestaurantName() + " — "
                        : "";
                String name = meal.getName() != null ? meal.getName() : "Meal";
                double price = getMealPrice(meal);
                int calories = meal.getCalories() != null ? meal.getCalories() : 0;
                double protein = meal.getProtein() != null ? meal.getProtein() : 0.0;

                Label nameLabel = new Label(rest + name);
                nameLabel.setStyle("-fx-text-fill: #313144; -fx-font-size: 13px; -fx-font-weight: bold;");

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label priceLabel = new Label(String.format("$%.2f", price));
                priceLabel.setStyle("-fx-text-fill: #313144; -fx-font-size: 13px; -fx-min-width: 60;");
                priceLabel.setAlignment(Pos.CENTER_RIGHT);

                Label calLabel = new Label(calories + " kcal");
                calLabel.setStyle("-fx-text-fill: #748091; -fx-font-size: 12px; -fx-min-width: 75;");
                calLabel.setAlignment(Pos.CENTER_RIGHT);

                Label protLabel = new Label(String.format("%.0f g protein", protein));
                protLabel.setStyle("-fx-text-fill: #748091; -fx-font-size: 12px; -fx-min-width: 85;");
                protLabel.setAlignment(Pos.CENTER_RIGHT);

                HBox row = new HBox(12, nameLabel, spacer, priceLabel, calLabel, protLabel);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
                setText(null);
                updateStyle();
            }
        });
    }

    /**
     * Configures the cell factory for the selected weekly plan {@link ListView},
     * displaying an optional meal-slot badge alongside the meal name and price.
     *
     * @param listView the selected meals list view to configure
     */
    private void setupSelectedMealCellFactory(ListView<Meal> listView) {
        if (listView == null)
            return;
        listView.setCellFactory(lv -> new ListCell<Meal>() {
            {
                selectedProperty().addListener((obs, oldVal, newVal) -> updateStyle());
            }

            private void updateStyle() {
                if (isEmpty() || getItem() == null) {
                    setStyle("-fx-background-color: transparent;");
                } else if (isSelected()) {
                    setStyle("-fx-background-color: #FFF4EE; -fx-background-radius: 8; -fx-border-color: #F15A22; -fx-border-radius: 8; -fx-border-width: 1; -fx-padding: 8 12 8 12;");
                } else {
                    setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8; -fx-border-color: transparent; -fx-padding: 8 12 8 12;");
                }
            }

            @Override
            protected void updateItem(Meal meal, boolean empty) {
                super.updateItem(meal, empty);
                if (empty || meal == null) {
                    setText(null);
                    setGraphic(null);
                    updateStyle();
                    return;
                }

                String assignedSlot = getMealSlot(meal);
                String name = meal.getName() != null ? meal.getName() : "Meal";
                double price = getMealPrice(meal);

                Label nameLabel = new Label(name);
                nameLabel.setStyle("-fx-text-fill: #313144; -fx-font-size: 13px; -fx-font-weight: bold;");

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label priceLabel = new Label(String.format("$%.2f", price));
                priceLabel.setStyle("-fx-text-fill: #313144; -fx-font-size: 13px;");

                HBox row;
                if (!assignedSlot.isEmpty()) {
                    Label slotLabel = new Label(assignedSlot);
                    slotLabel.setStyle("-fx-text-fill: #F15A22; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-color: #FFF4EE; -fx-background-radius: 4; -fx-padding: 2 6 2 6;");
                    row = new HBox(8, slotLabel, nameLabel, spacer, priceLabel);
                } else {
                    row = new HBox(10, nameLabel, spacer, priceLabel);
                }
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
                setText(null);
                updateStyle();
            }
        });
    }

    /**
     * Resolves the effective price of a meal, falling back to its historical price
     * or {@code 0.0} when no price is present.
     *
     * @param meal the meal whose price is queried
     * @return the resolved meal price in USD
     */
    private double getMealPrice(Meal meal) {
        if (meal.getPrice() != null) {
            return meal.getPrice();
        }
        if (meal.getHistoricalPrice() != null) {
            return meal.getHistoricalPrice();
        }
        return 0.0;
    }

    /**
     * Constructs a fallback sample {@link Meal} when the CSV dataset is unavailable.
     *
     * @param id         unique meal identifier
     * @param name       meal display name
     * @param restaurant campus restaurant name
     * @param price      price in USD
     * @param calories   calorie count in kcal
     * @param protein    protein in grams
     * @param carbs      carbohydrates in grams
     * @param fat        fat in grams
     * @param sugar      sugar in grams
     * @return a populated {@link Meal} instance
     */
    private Meal createSampleMeal(String id, String name, String restaurant, double price, int calories, double protein,
            double carbs, double fat, double sugar) {
        Meal meal = new Meal();
        meal.setMealId(id);
        meal.setName(name);
        meal.setRestaurantName(restaurant);
        meal.setPrice(price);
        meal.setCalories(calories);
        meal.setProtein(protein);
        meal.setCarbs(carbs);
        meal.setFat(fat);
        meal.setSugar(sugar);
        return meal;
    }

    /**
     * Handles the "Add to Weekly Plan (+)" button click by adding the currently
     * highlighted meal from the available meals list to the user's weekly plan.
     *
     * @param event the JavaFX action event triggered by the button
     */
    @FXML
    private void onFoodListSelection(ActionEvent event) {
        if (selectableMealsListView != null) {
            Meal selected = selectableMealsListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                addMealToPlan(selected);
            }
        }
    }

    /**
     * Handles the "Remove Selected (-)" button click by removing the highlighted
     * meal (or the first meal if none is selected) from the user's weekly plan.
     *
     * @param event the JavaFX action event triggered by the button
     */
    @FXML
    private void onFoodListDeselection(ActionEvent event) {
        if (selectedMealsListView != null) {
            int idx = selectedMealsListView.getSelectionModel().getSelectedIndex();
            if (idx < 0 && !selectedMeals.isEmpty()) {
                idx = 0;
            }
            if (idx >= 0) {
                removeMealFromPlanAt(idx);
            }
        }
    }

    /**
     * Adds a meal to the weekly selected plan without assigning a Home meal time yet.
     */
    public void addMealToPlan(Meal meal) {
        addMealToPlan(meal, (String) null);
    }

    /**
     * Adds a meal to the weekly selected plan and updates budget and nutrition totals.
     */
    public void addMealToPlan(Meal meal, String preferredSlot) {
        if (meal == null) {
            return;
        }
        Meal entry = copyMealForPlan(meal);
        selectedMeals.add(entry);
        if (preferredSlot != null && !preferredSlot.isBlank()) {
            assignMealSlot(entry, preferredSlot);
        }
        budget.addExpense(getMealPrice(entry));
        refreshListViews();
        calculateDailyNutrition();
        updateBudgetDisplay();
    }

    /**
     * Removes a meal from the weekly selected plan by index and updates budget,
     * nutrition totals, and any matching Today's Meals entries on Home.
     */
    public void removeMealFromPlanAt(int index) {
        if (index < 0 || index >= selectedMeals.size()) {
            return;
        }
        Meal removed = selectedMeals.remove(index);
        mealSlots.remove(removed);
        budget.removeExpense(getMealPrice(removed));
        refreshListViews();
        calculateDailyNutrition();
        updateBudgetDisplay();
        if (homeController != null) {
            homeController.removeMealFromToday(removed);
            homeController.syncFromBudgetController();
        }
    }

    /**
     * Assigns a Home meal-time slot (e.g., BREAKFAST, LUNCH, DINNER, SNACK) to a
     * meal in the weekly plan if it is not already assigned to a slot.
     *
     * @param meal the selected meal entry
     * @param slot the meal-time slot label to assign
     * @return {@code true} if the slot was assigned; {@code false} otherwise
     */
    public boolean assignMealSlot(Meal meal, String slot) {
        if (meal == null || slot == null || slot.isBlank() || mealSlots.containsKey(meal)) {
            return false;
        }
        mealSlots.put(meal, slot.trim().toUpperCase());
        if (selectedMealsListView != null) {
            selectedMealsListView.refresh();
        }
        return true;
    }

    /**
     * Clears the assigned Home meal-time slot from a planned meal when it matches
     * the specified slot (or unconditionally if {@code slot} is {@code null}).
     *
     * @param meal the planned meal entry to unassign
     * @param slot the expected slot label, or {@code null} to clear any slot
     */
    public void unassignMealSlot(Meal meal, String slot) {
        if (meal == null) {
            return;
        }
        String current = mealSlots.get(meal);
        if (current != null && (slot == null || current.equalsIgnoreCase(slot.trim()))) {
            mealSlots.remove(meal);
        }
        if (selectedMealsListView != null) {
            selectedMealsListView.refresh();
        }
    }

    /**
     * Checks whether a planned meal currently has an assigned Home meal-time slot.
     *
     * @param meal the planned meal entry to check
     * @return {@code true} if the meal is assigned to a slot; {@code false} otherwise
     */
    public boolean isMealAssigned(Meal meal) {
        return meal != null && mealSlots.containsKey(meal);
    }

    /**
     * Returns all selected meals in the weekly plan that have not yet been assigned
     * to a Home meal-time slot.
     *
     * @return list of unassigned {@link Meal} entries
     */
    public List<Meal> getUnassignedSelectedMeals() {
        List<Meal> unassigned = new ArrayList<>();
        for (Meal m : selectedMeals) {
            if (!mealSlots.containsKey(m)) {
                unassigned.add(m);
            }
        }
        return unassigned;
    }

    /**
     * Returns the assigned meal-time slot label for a planned meal, or an empty
     * string if unassigned.
     *
     * @param meal the planned meal entry
     * @return the uppercase slot label, or {@code ""} if none is assigned
     */
    public String getMealSlot(Meal meal) {
        if (meal == null) {
            return "";
        }
        return mealSlots.getOrDefault(meal, "");
    }

    /**
     * Public accessor for resolving a meal's effective price in USD.
     *
     * @param meal the meal whose price is queried
     * @return the resolved meal price in USD
     */
    public double resolveMealPrice(Meal meal) {
        return getMealPrice(meal);
    }

    /**
     * Creates a shallow copy of a catalog {@link Meal} so individual plan entries
     * maintain distinct identity for slot tracking.
     *
     * @param src the source catalog meal
     * @return a copied {@link Meal} instance with matching attributes
     */
    private Meal copyMealForPlan(Meal src) {
        Meal copy = new Meal();
        copy.setMealId(src.getMealId());
        copy.setRestaurantId(src.getRestaurantId());
        copy.setRestaurantName(src.getRestaurantName());
        copy.setName(src.getName());
        copy.setCategory(src.getCategory());
        copy.setServingSize(src.getServingSize());
        copy.setCalories(src.getCalories());
        copy.setProtein(src.getProtein());
        copy.setCarbs(src.getCarbs());
        copy.setFat(src.getFat());
        copy.setSugar(src.getSugar());
        copy.setPrice(src.getPrice());
        copy.setHistoricalPrice(src.getHistoricalPrice());
        copy.setAllergens(src.getAllergens());
        copy.setDietaryTags(src.getDietaryTags());
        return copy;
    }

    /**
     * Filters all loaded campus meals according to the user's dietary preferences
     * and allergen restrictions.
     *
     * @param preferences list of dietary preferences and allergens from {@link User}
     * @return filtered list of meals permitted for selection
     */
    public ArrayList<Meal> filterSelectableMeals(ArrayList<String> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            return new ArrayList<>(this.allMeals);
        }

        ArrayList<Meal> filtered = new ArrayList<>();
        for (Meal meal : this.allMeals) {
            boolean allowed = true;
            String name = meal.getName() != null ? meal.getName().toLowerCase() : "";
            String allergens = meal.getAllergens() != null ? meal.getAllergens().toLowerCase() : "";
            String tags = meal.getDietaryTags() != null ? meal.getDietaryTags().toLowerCase() : "";

            for (String pref : preferences) {
                if (pref == null || pref.isBlank())
                    continue;
                String lowerPref = pref.toLowerCase().trim();

                switch (lowerPref) {
                    case "eggs", "egg" -> {
                        if (EGG_PATTERN.matcher(allergens).find() || EGG_PATTERN.matcher(name).find()) {
                            allowed = false;
                        }
                    }
                    case "peanuts", "peanut" -> {
                        if (PEANUT_PATTERN.matcher(allergens).find() || PEANUT_PATTERN.matcher(name).find()) {
                            allowed = false;
                        }
                    }
                    case "soy" -> {
                        if (allergens.contains("soy") || SOY_NAME_PATTERN.matcher(name).find()) {
                            allowed = false;
                        }
                    }
                    case "wheat" -> {
                        if (allergens.contains("wheat") || WHEAT_GLUTEN_NAME_PATTERN.matcher(name).find()) {
                            allowed = false;
                        }
                    }
                    case "fish" -> {
                        if (allergens.contains("fish") || FISH_NAME_PATTERN.matcher(name).find()) {
                            allowed = false;
                        }
                    }
                    case "shellfish" -> {
                        if (SHELLFISH_PATTERN.matcher(allergens).find() || SHELLFISH_PATTERN.matcher(name).find()) {
                            allowed = false;
                        }
                    }
                    case "gluten-free" -> {
                        if (!tags.contains("gluten-free") && (allergens.contains("wheat")
                                || allergens.contains("gluten")
                                || WHEAT_GLUTEN_NAME_PATTERN.matcher(name).find())) {
                            allowed = false;
                        }
                    }
                    case "vegetarian" -> {
                        if (!tags.contains("vegetarian") && !tags.contains("vegan")
                                && (LAND_MEAT_PATTERN.matcher(name).find() || SEAFOOD_PATTERN.matcher(name).find()
                                || allergens.contains("fish") || SHELLFISH_PATTERN.matcher(allergens).find())) {
                            allowed = false;
                        }
                    }
                    case "vegan" -> {
                        if (!tags.contains("vegan")
                                && (LAND_MEAT_PATTERN.matcher(name).find() || SEAFOOD_PATTERN.matcher(name).find()
                                || allergens.contains("milk") || EGG_PATTERN.matcher(allergens).find()
                                || allergens.contains("fish") || SHELLFISH_PATTERN.matcher(allergens).find()
                                || DAIRY_EGG_NAME_PATTERN.matcher(name).find())) {
                            allowed = false;
                        }
                    }
                    case "pescatarian" -> {
                        if (LAND_MEAT_PATTERN.matcher(name).find()) {
                            allowed = false;
                        }
                    }
                    case "high protein" -> {
                        if (meal.getProtein() == null || meal.getProtein() < 20.0) {
                            allowed = false;
                        }
                    }
                    default -> {
                        if (!allergens.isEmpty() && allergens.contains(lowerPref)) {
                            allowed = false;
                        }
                    }
                }

                if (!allowed) {
                    break;
                }
            }
            if (allowed) {
                filtered.add(meal);
            }
        }
        return filtered;
    }

    /**
     * Totals calories, protein, carbohydrates, fat, and sugar across all selected
     * meals and updates the nutrition labels and progress bars against weekly limits.
     */
    public void calculateDailyNutrition() {
        totalCalories = 0;
        totalProtein = 0.0;
        totalCarbs = 0.0;
        totalFat = 0.0;
        totalSugar = 0.0;

        for (Meal meal : selectedMeals) {
            if (meal.getCalories() != null)
                totalCalories += meal.getCalories();
            if (meal.getProtein() != null)
                totalProtein += meal.getProtein();
            if (meal.getCarbs() != null)
                totalCarbs += meal.getCarbs();
            if (meal.getFat() != null)
                totalFat += meal.getFat();
            if (meal.getSugar() != null)
                totalSugar += meal.getSugar();
        }

        updateNutrientMetric(totalCaloriesLabel, caloriesProgressBar,
                String.format("%,d / %,d kcal", totalCalories, WEEKLY_CALORIES_LIMIT),
                (double) totalCalories / WEEKLY_CALORIES_LIMIT, totalCalories > WEEKLY_CALORIES_LIMIT);

        updateNutrientMetric(totalProteinLabel, proteinProgressBar,
                String.format("%.1f / %,.0f g", totalProtein, WEEKLY_PROTEIN_LIMIT),
                totalProtein / WEEKLY_PROTEIN_LIMIT, totalProtein > WEEKLY_PROTEIN_LIMIT);

        updateNutrientMetric(totalCarbsLabel, carbsProgressBar,
                String.format("%.1f / %,.0f g", totalCarbs, WEEKLY_CARBS_LIMIT),
                totalCarbs / WEEKLY_CARBS_LIMIT, totalCarbs > WEEKLY_CARBS_LIMIT);

        updateNutrientMetric(totalFatLabel, fatProgressBar,
                String.format("%.1f / %,.0f g", totalFat, WEEKLY_FAT_LIMIT),
                totalFat / WEEKLY_FAT_LIMIT, totalFat > WEEKLY_FAT_LIMIT);

        updateNutrientMetric(totalSugarLabel, sugarProgressBar,
                String.format("%.1f / %,.0f g", totalSugar, WEEKLY_SUGAR_LIMIT),
                totalSugar / WEEKLY_SUGAR_LIMIT, totalSugar > WEEKLY_SUGAR_LIMIT);
    }

    /**
     * Updates a single nutrition metric's text label and progress bar, applying
     * over-limit styling when the weekly ceiling is exceeded.
     *
     * @param label     the label displaying the metric total and limit
     * @param bar       the progress bar representing weekly limit usage
     * @param text      formatted metric text to display
     * @param ratio     current-to-limit ratio used to clamp bar progress between 0 and 1
     * @param overLimit {@code true} if the weekly limit has been exceeded
     */
    private void updateNutrientMetric(Label label, ProgressBar bar, String text, double ratio, boolean overLimit) {
        if (label != null) {
            label.setText(text);
            label.setStyle(overLimit
                    ? "-fx-text-fill: #E53935; -fx-font-size: 13px; -fx-font-weight: bold;"
                    : "-fx-text-fill: #748091; -fx-font-size: 13px;");
        }
        if (bar != null) {
            bar.setProgress(Math.max(0.0, Math.min(1.0, ratio)));
            if (overLimit) {
                if (!bar.getStyleClass().contains("mm-progress-over")) {
                    bar.getStyleClass().add("mm-progress-over");
                }
            } else {
                bar.getStyleClass().remove("mm-progress-over");
            }
        }
    }

    /**
     * Refreshes the weekly budget labels, progress bar, and status indicator,
     * switching to red warning styling when spending exceeds the weekly limit.
     */
    public void updateBudgetDisplay() {
        if (budget == null) {
            return;
        }

        double limit = budget.getWeeklyLimit();
        double spent = budget.getSpentAmount();
        double remaining = budget.getRemainingBudget();

        if (weeklyLimitLabel != null) {
            weeklyLimitLabel.setText(String.format("$%.2f", limit));
        }
        if (spentAmountLabel != null) {
            spentAmountLabel.setText(String.format("$%.2f", spent));
        }
        if (usedOfLimitLabel != null) {
            usedOfLimitLabel.setText(String.format("of $%.2f used", limit));
        }
        if (budgetProgressBar != null) {
            double progress = limit > 0 ? Math.min(1.0, Math.max(0.0, spent / limit)) : 0.0;
            budgetProgressBar.setProgress(progress);
            if (remaining < 0) {
                if (!budgetProgressBar.getStyleClass().contains("mm-progress-over")) {
                    budgetProgressBar.getStyleClass().add("mm-progress-over");
                }
            } else {
                budgetProgressBar.getStyleClass().remove("mm-progress-over");
            }
        }

        if (remainingBudgetLabel != null) {
            remainingBudgetLabel.setText(String.format("$%.2f", remaining));

            if (remaining < 0) {
                remainingBudgetLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 18px; -fx-font-weight: bold;");
                if (budgetStatusLabel != null) {
                    budgetStatusLabel.setText(String.format("Over Budget by $%.2f", Math.abs(remaining)));
                    budgetStatusLabel.setStyle("-fx-text-fill: #E53935; -fx-font-size: 13px; -fx-font-weight: bold;");
                }
            } else {
                remainingBudgetLabel.setStyle("-fx-text-fill: #34775C; -fx-font-size: 18px; -fx-font-weight: bold;");
                if (budgetStatusLabel != null) {
                    budgetStatusLabel.setText("You're comfortably within your budget.");
                    budgetStatusLabel.setStyle("-fx-text-fill: #748091; -fx-font-size: 13px;");
                }
            }
        }
    }

    /**
     * Synchronizes both meal {@link ListView} controls with the underlying lists.
     */
    private void refreshListViews() {
        if (selectableMealsListView != null) {
            selectableMealsListView.setItems(FXCollections.observableArrayList(selectableMeals));
        }
        if (selectedMealsListView != null) {
            selectedMealsListView.setItems(FXCollections.observableArrayList(selectedMeals));
        }
    }

    /**
     * Initializes controller state with the logged-in user when switching views.
     *
     * @param user the currently logged-in {@link User}
     */
    public void initData(User user) {
        setUser(user);
    }

    /**
     * Returns the current {@link Budget} model managed by this controller.
     *
     * @return the active weekly budget
     */
    public Budget getBudget() {
        return budget;
    }

    /**
     * Replaces the active {@link Budget} model, syncs the user's budget limit if
     * present, and refreshes the budget UI.
     *
     * @param budget the {@link Budget} instance to set
     */
    public void setBudget(Budget budget) {
        this.budget = budget;
        if (user != null && budget != null) {
            user.setBudget(budget.getWeeklyLimit());
        }
        updateBudgetDisplay();
    }

    /**
     * Returns the list of meals currently selected in the user's weekly plan.
     *
     * @return list of selected {@link Meal} entries
     */
    public ArrayList<Meal> getSelectedMeals() {
        return selectedMeals;
    }

    /**
     * Returns the filtered list of campus meals available for selection.
     *
     * @return list of selectable {@link Meal} entries
     */
    public ArrayList<Meal> getSelectableMeals() {
        return selectableMeals;
    }

    /**
     * Returns the currently active {@link User}.
     *
     * @return the active user
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the active {@link User}, preserves any accumulated spent amount under
     * the user's weekly budget limit, re-filters available meals, and refreshes the UI.
     *
     * @param user the {@link User} to apply
     */
    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            double limit = user.getBudget() > 0 ? user.getBudget() : 75.0;
            double currentSpent = this.budget != null ? this.budget.getSpentAmount() : 0.0;
            this.budget = new Budget(limit, currentSpent);
            this.selectableMeals = filterSelectableMeals(user.getPreferences());
            refreshListViews();
            updateBudgetDisplay();
        }
    }

    /**
     * Returns the total calories across all currently selected meals.
     *
     * @return total calories in kcal
     */
    public int getTotalCalories() {
        return totalCalories;
    }

    /**
     * Returns the total protein across all currently selected meals.
     *
     * @return total protein in grams
     */
    public double getTotalProtein() {
        return totalProtein;
    }

    /**
     * Returns the total carbohydrates across all currently selected meals.
     *
     * @return total carbohydrates in grams
     */
    public double getTotalCarbs() {
        return totalCarbs;
    }

    /**
     * Returns the total fat across all currently selected meals.
     *
     * @return total fat in grams
     */
    public double getTotalFat() {
        return totalFat;
    }

    /**
     * Returns the total sugar across all currently selected meals.
     *
     * @return total sugar in grams
     */
    public double getTotalSugar() {
        return totalSugar;
    }
}
