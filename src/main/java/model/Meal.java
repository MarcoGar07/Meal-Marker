package model;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a meal item along with nutritional facts, pricing, verification status,
 * source links, and dietary details. Also provides a utility method to load meal
 * records from a CSV file.
 * @author Michael Garcia
 * @author Contributor: Nathan Gibussa
 */
public class Meal {

    // Basic meal information
    private String mealId;
    private String restaurantId;
    private String restaurantName;
    private String name;
    private String category;
    private String servingSize;

    // Nutritional information
    private Integer calories;
    private Double protein;
    private Double carbs;
    private Double fat;
    private Double sugar;

    // Pricing information
    private Double price;
    private Double historicalPrice;

    // Verification and source information
    private String dataStatus;
    private boolean campusVerified;
    private boolean priceVerified;
    private String nutritionBasis;
    private String itemSourceUrl;
    private String nutritionSourceUrl;
    private String lastResearched;
    private String notes;

    // Dietary information
    private String allergens;
    private String dietaryTags;

    /**
     * Creates an empty {@code Meal} instance with default field values.
     */
    public Meal() {
    }

    /**
     * Reads meal records from a UTF-8 CSV file and maps each non-blank row into a
     * {@code Meal} object based on header column names.
     *
     * @param file the CSV file containing meal data
     * @return a list of parsed {@code Meal} objects; empty if the file has no rows
     * @throws IOException if an I/O error occurs while reading the file
     * @throws NumberFormatException if numeric columns contain non-numeric values
     */
    public static List<Meal> loadMeals(File file) throws IOException {

        List<Meal> meals = new ArrayList<>();

        // Read the CSV file
        String csvContent = Files.readString(
                file.toPath(), StandardCharsets.UTF_8);

        List<List<String>> records = parseCsv(csvContent);

        if (records.isEmpty()) {
            return meals;
        }

        // First row contains the column names
        List<String> headers = records.get(0);

        // Remove UTF-8 BOM if present
        if (!headers.isEmpty()) {
            headers.set(0, headers.get(0).replace("\uFEFF", ""));
        }

        // Create a map to locate columns by their names
        Map<String, Integer> columnIndexes = new HashMap<>();

        for (int i = 0; i < headers.size(); i++) {
            columnIndexes.put(headers.get(i).trim(), i);
        }

        // Process the remaining rows
        for (int i = 1; i < records.size(); i++) {

            List<String> row = records.get(i);

            // Skip empty rows
            if (row.isEmpty() || row.stream().allMatch(String::isBlank)) {
                continue;
            }

            Meal meal = new Meal();

            meal.setMealId(getColumn(row, columnIndexes, "meal_id"));
            meal.setRestaurantId(getColumn(row, columnIndexes, "restaurant_id"));
            meal.setRestaurantName(getColumn(row, columnIndexes, "restaurant_name"));
            meal.setName(getColumn(row, columnIndexes, "item_name"));
            meal.setCategory(getColumn(row, columnIndexes, "category"));
            meal.setServingSize(getColumn(row, columnIndexes, "serving_size"));

            meal.setCalories(parseInteger(
                    getColumn(row, columnIndexes, "calories")));

            meal.setProtein(parseDouble(
                    getColumn(row, columnIndexes, "protein_g")));

            meal.setCarbs(parseDouble(
                    getColumn(row, columnIndexes, "carbs_g")));

            meal.setFat(parseDouble(
                    getColumn(row, columnIndexes, "fat_g")));

            meal.setSugar(parseDouble(
                    getColumn(row, columnIndexes, "sugar_g")));

            meal.setPrice(parseDouble(
                    getColumn(row, columnIndexes, "price_usd")));

            meal.setHistoricalPrice(parseDouble(
                    getColumn(row, columnIndexes, "historical_price_usd")));

            meal.setDataStatus(getColumn(row, columnIndexes, "data_status"));

            meal.setCampusVerified(
                    getColumn(row, columnIndexes, "campus_item_verified_2026"));

            meal.setPriceVerified(
                    getColumn(row, columnIndexes, "price_verified_2026"));

            meal.setNutritionBasis(
                    getColumn(row, columnIndexes, "nutrition_basis"));

            meal.setItemSourceUrl(
                    getColumn(row, columnIndexes, "item_source_url"));

            meal.setNutritionSourceUrl(
                    getColumn(row, columnIndexes, "nutrition_source_url"));

            meal.setLastResearched(
                    getColumn(row, columnIndexes, "last_researched"));

            meal.setNotes(getColumn(row, columnIndexes, "notes"));

            meal.setAllergens(getColumn(row, columnIndexes, "allergens"));

            meal.setDietaryTags(getColumn(row, columnIndexes, "dietary_tags"));

            meals.add(meal);
        }

        return meals;
    }

    /**
     * Returns the trimmed value for a named column from a CSV row, or an empty string
     * if the column name is missing or out of bounds for the row.
     *
     * @param row the list of cell values for a single CSV row
     * @param columnIndexes map of trimmed column headers to zero-based column indexes
     * @param columnName the target column header name
     * @return the trimmed cell value, or {@code ""} if unavailable
     */
    private static String getColumn(
            List<String> row,
            Map<String, Integer> columnIndexes,
            String columnName) {

        Integer index = columnIndexes.get(columnName);

        if (index == null || index >= row.size()) {
            return "";
        }

        return row.get(index).trim();
    }

    /**
     * Parses raw CSV text into rows and fields, handling quoted values, escaped double
     * quotes ({@code ""}), and LF or CRLF line endings.
     *
     * @param content the raw CSV string content
     * @return a list of parsed rows, where each row is a list of field strings
     */
    private static List<List<String>> parseCsv(String content) {

        List<List<String>> records = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < content.length(); i++) {

            char current = content.charAt(i);

            if (insideQuotes) {

                if (current == '"') {

                    // Two quotation marks represent one literal quotation mark
                    if (i + 1 < content.length()
                            && content.charAt(i + 1) == '"') {

                        field.append('"');
                        i++;

                    } else {
                        insideQuotes = false;
                    }

                } else {
                    field.append(current);
                }

            } else {

                if (current == '"' && field.length() == 0) {
                    insideQuotes = true;

                } else if (current == ',') {
                    row.add(field.toString());
                    field.setLength(0);

                } else if (current == '\n' || current == '\r') {

                    row.add(field.toString());
                    field.setLength(0);

                    records.add(row);
                    row = new ArrayList<>();

                    // Handle Windows CRLF line endings
                    if (current == '\r'
                            && i + 1 < content.length()
                            && content.charAt(i + 1) == '\n') {
                        i++;
                    }

                } else {
                    field.append(current);
                }
            }
        }

        // Add the final field and row
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            records.add(row);
        }

        return records;
    }

    /**
     * Parses a trimmed string into a {@code Double}, returning {@code null} when null or
     * blank.
     *
     * @param value the string value to parse
     * @return the parsed {@code Double}, or {@code null} if blank
     * @throws NumberFormatException if the non-blank value is not a valid double
     */
    private static Double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return Double.parseDouble(value.trim());
    }

    /**
     * Parses a trimmed string into an {@code Integer}, returning {@code null} when null
     * or blank.
     *
     * @param value the string value to parse
     * @return the parsed {@code Integer}, or {@code null} if blank
     * @throws NumberFormatException if the non-blank value is not a valid integer
     */
    private static Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return Integer.parseInt(value.trim());
    }

    /**
     * Converts a CSV string flag to a boolean by checking for a case-insensitive
     * {@code "Yes"} match.
     *
     * @param value the string flag value
     * @return {@code true} if the trimmed value equals {@code "Yes"} ignoring case;
     *         {@code false} otherwise
     */
    private static boolean parseBoolean(String value) {
        return value != null && value.trim().equalsIgnoreCase("Yes");
    }

    // Getters and setters

    /**
     * Returns the unique meal identifier.
     *
     * @return the meal ID
     */
    public String getMealId() {
        return mealId;
    }

    /**
     * Sets the unique meal identifier.
     *
     * @param mealId the meal ID to set
     */
    public void setMealId(String mealId) {
        this.mealId = mealId;
    }

    /**
     * Returns the identifier of the restaurant offering this meal.
     *
     * @return the restaurant ID
     */
    public String getRestaurantId() {
        return restaurantId;
    }

    /**
     * Sets the identifier of the restaurant offering this meal.
     *
     * @param restaurantId the restaurant ID to set
     */
    public void setRestaurantId(String restaurantId) {
        this.restaurantId = restaurantId;
    }

    /**
     * Returns the display name of the restaurant.
     *
     * @return the restaurant name
     */
    public String getRestaurantName() {
        return restaurantName;
    }

    /**
     * Sets the display name of the restaurant.
     *
     * @param restaurantName the restaurant name to set
     */
    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    /**
     * Returns the name of the meal item.
     *
     * @return the meal name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the meal item.
     *
     * @param name the meal name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the menu or item category of the meal.
     *
     * @return the meal category
     */
    public String getCategory() {
        return category;
    }

    /**
     * Sets the menu or item category of the meal.
     *
     * @param category the meal category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }

    /**
     * Returns the serving size description.
     *
     * @return the serving size
     */
    public String getServingSize() {
        return servingSize;
    }

    /**
     * Sets the serving size description.
     *
     * @param servingSize the serving size to set
     */
    public void setServingSize(String servingSize) {
        this.servingSize = servingSize;
    }

    /**
     * Returns the calorie count for the meal.
     *
     * @return the calories, or {@code null} if not specified
     */
    public Integer getCalories() {
        return calories;
    }

    /**
     * Sets the calorie count for the meal.
     *
     * @param calories the calories to set, or {@code null} if unspecified
     */
    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    /**
     * Returns the protein content in grams.
     *
     * @return the protein in grams, or {@code null} if not specified
     */
    public Double getProtein() {
        return protein;
    }

    /**
     * Sets the protein content in grams.
     *
     * @param protein the protein in grams to set, or {@code null} if unspecified
     */
    public void setProtein(Double protein) {
        this.protein = protein;
    }

    /**
     * Returns the carbohydrate content in grams.
     *
     * @return the carbohydrates in grams, or {@code null} if not specified
     */
    public Double getCarbs() {
        return carbs;
    }

    /**
     * Sets the carbohydrate content in grams.
     *
     * @param carbs the carbohydrates in grams to set, or {@code null} if unspecified
     */
    public void setCarbs(Double carbs) {
        this.carbs = carbs;
    }

    /**
     * Returns the fat content in grams.
     *
     * @return the fat in grams, or {@code null} if not specified
     */
    public Double getFat() {
        return fat;
    }

    /**
     * Sets the fat content in grams.
     *
     * @param fat the fat in grams to set, or {@code null} if unspecified
     */
    public void setFat(Double fat) {
        this.fat = fat;
    }

    /**
     * Returns the sugar content in grams.
     *
     * @return the sugar in grams, or {@code null} if not specified
     */
    public Double getSugar() {
        return sugar;
    }

    /**
     * Sets the sugar content in grams.
     *
     * @param sugar the sugar in grams to set, or {@code null} if unspecified
     */
    public void setSugar(Double sugar) {
        this.sugar = sugar;
    }

    /**
     * Returns the current price in USD.
     *
     * @return the current price in USD, or {@code null} if not specified
     */
    public Double getPrice() {
        return price;
    }

    /**
     * Sets the current price in USD.
     *
     * @param price the current price in USD to set, or {@code null} if unspecified
     */
    public void setPrice(Double price) {
        this.price = price;
    }

    /**
     * Returns the prior or historical price in USD.
     *
     * @return the historical price in USD, or {@code null} if not specified
     */
    public Double getHistoricalPrice() {
        return historicalPrice;
    }

    /**
     * Sets the prior or historical price in USD.
     *
     * @param historicalPrice the historical price in USD to set, or {@code null} if
     *                        unspecified
     */
    public void setHistoricalPrice(Double historicalPrice) {
        this.historicalPrice = historicalPrice;
    }

    /**
     * Returns the record data status label.
     *
     * @return the data status
     */
    public String getDataStatus() {
        return dataStatus;
    }

    /**
     * Sets the record data status label.
     *
     * @param dataStatus the data status to set
     */
    public void setDataStatus(String dataStatus) {
        this.dataStatus = dataStatus;
    }

    /**
     * Indicates whether the meal item was verified on campus in 2026.
     *
     * @return {@code true} if verified on campus; {@code false} otherwise
     */
    public boolean isCampusVerified() {
        return campusVerified;
    }

    /**
     * Sets campus verification status from a CSV string flag (such as {@code "Yes"}).
     *
     * @param campusVerified the string flag indicating campus verification
     */
    public void setCampusVerified(String campusVerified) {
        this.campusVerified = parseBoolean(campusVerified);
    }

    /**
     * Indicates whether the meal price was verified in 2026.
     *
     * @return {@code true} if the price is verified; {@code false} otherwise
     */
    public boolean isPriceVerified() {
        return priceVerified;
    }

    /**
     * Sets price verification status from a CSV string flag (such as {@code "Yes"}).
     *
     * @param priceVerified the string flag indicating price verification
     */
    public void setPriceVerified(String priceVerified) {
        this.priceVerified = parseBoolean(priceVerified);
    }

    /**
     * Returns the basis used for nutritional values (for example, per serving or per
     * item).
     *
     * @return the nutrition basis
     */
    public String getNutritionBasis() {
        return nutritionBasis;
    }

    /**
     * Sets the basis used for nutritional values.
     *
     * @param nutritionBasis the nutrition basis to set
     */
    public void setNutritionBasis(String nutritionBasis) {
        this.nutritionBasis = nutritionBasis;
    }

    /**
     * Returns the source URL for the meal item details.
     *
     * @return the item source URL
     */
    public String getItemSourceUrl() {
        return itemSourceUrl;
    }

    /**
     * Sets the source URL for the meal item details.
     *
     * @param itemSourceUrl the item source URL to set
     */
    public void setItemSourceUrl(String itemSourceUrl) {
        this.itemSourceUrl = itemSourceUrl;
    }

    /**
     * Returns the source URL for the nutritional information.
     *
     * @return the nutrition source URL
     */
    public String getNutritionSourceUrl() {
        return nutritionSourceUrl;
    }

    /**
     * Sets the source URL for the nutritional information.
     *
     * @param nutritionSourceUrl the nutrition source URL to set
     */
    public void setNutritionSourceUrl(String nutritionSourceUrl) {
        this.nutritionSourceUrl = nutritionSourceUrl;
    }

    /**
     * Returns the date or label indicating when the meal data was last researched.
     *
     * @return the last researched value
     */
    public String getLastResearched() {
        return lastResearched;
    }

    /**
     * Sets the date or label indicating when the meal data was last researched.
     *
     * @param lastResearched the last researched value to set
     */
    public void setLastResearched(String lastResearched) {
        this.lastResearched = lastResearched;
    }

    /**
     * Returns additional notes associated with the meal record.
     *
     * @return the notes string
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Sets additional notes associated with the meal record.
     *
     * @param notes the notes string to set
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Returns allergen information for the meal.
     *
     * @return the allergens string
     */
    public String getAllergens() {
        return allergens;
    }

    /**
     * Sets allergen information for the meal.
     *
     * @param allergens the allergens string to set
     */
    public void setAllergens(String allergens) {
        this.allergens = allergens;
    }

    /**
     * Returns dietary tags associated with the meal.
     *
     * @return the dietary tags string
     */
    public String getDietaryTags() {
        return dietaryTags;
    }

    /**
     * Sets dietary tags associated with the meal.
     *
     * @param dietaryTags the dietary tags string to set
     */
    public void setDietaryTags(String dietaryTags) {
        this.dietaryTags = dietaryTags;
    }

    /**
     * Returns a summary string representation of key meal fields.
     *
     * @return a formatted string containing meal ID, name, restaurant name, price,
     *         and calories
     */
    @Override
    public String toString() {
        return "Meal{" +
                "mealId='" + mealId + '\'' +
                ", name='" + name + '\'' +
                ", restaurantName='" + restaurantName + '\'' +
                ", price=" + price +
                ", calories=" + calories +
                '}';
    }
}