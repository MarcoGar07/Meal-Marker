package edu.utsa.cs3443.mealmarker;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import model.WindowInfo;

/**
 * The UserGuideController handles the functionality of the buttons of the User Guide screen.
 * It manages displaying and closing pop-up windows for various topics.
 * @author Mathew Kuttner
 * @author Contributor Nathan Gibussa
 */
public class UserGuideController {
    /**
     * Array of {@link WindowInfo} objects holding the titles and information text for each topic.
     */
    private WindowInfo[] windows;

    /**
     * The container VBox that holds the pop-up information window.
     */
    @FXML
    private VBox windowVBox;

    /**
     * The Label displaying the currently open user guide topic.
     */
    @FXML
    private Label titleLabel;

    /**
     * The Text node displaying the detailed information for the respective topic.
     */
    @FXML
    private Text infoText;

    /**
     * Initializes the controller by populating the {@code windows} array with pre-defined titles and information.
     */
    @FXML
    private void initialize(){
        windows = new WindowInfo[5];

        String gettingStartedInfo = """
                Welcome to Meal Marker!

                This user guide will help get new and returning users oriented with the app. Given navigating to the user guide, you already understand how to get to the home, the budget & nutrition tab, and the profile & preferences tab!

                On this page you can learn how to change your preferences and finding and understanding the nutrition info regarding meals available only, for now, on campus! In addition, you can also learn about how to determine your budget for the meals you will have on campus. Also included on this page is a complete set of the features we have available on the app, so that you can find meal planning more convenient on campus!

                If you have any more questions, feel free to contact support:
                Phone: (###) ###-####
                Email: support@example.com""";

        String editingPreferencesInfo = """
                Switching to the Profile & Preferences tab, you are greeted with a page to change your account and login information as well as setting your diet preference by preset and allergy information.

                After making your selection or removing your selection, all you need to do is click on "Confirm Changes" to confirm the diet that most closely follows your health goals, allergy information, or being open to everything.""";

        String understandingBudgetInfo = """
                The budgeting tool will, at first, automatically give you a suggested meal plan that will fit within the boundaries of your preferences and budget.

                The budget will tell you how much money there's left to spend. It will let you go over, but will change the text color to red to indicate overspending.""";

        String locatingNutritionInfo = """
                In the Budgeting & Nutrition page, the top right chart will tell you the overall nutrition of all the currently selected meals to give you a good estimate of the totals if needed for dietary reasons. If a category goes over the specified limit, the text will become red.

                The bottom left list will display available campus meals aligned with your dietary preferences and allergens, along with their price and nutritional info.

                The bottom right list shows your currently selected meals so you can easily add or remove items from your weekly plan.""";

        String featuresInfo = """
                • Setting diet preferences and allergy information — Used to filter out meals that do not align with your goals or that may include an ingredient you could be allergic to.
                • Setting budget — Used to cap the amount of money you may spend on meals over the week.
                • Viewing nutrition info — Used to help you know how much nutrition you will get out of a meal.
                • Editing profile info — Used to update your identity and/or password to maintain access to your saved information.""";

        windows[0] = new WindowInfo("Getting Started", gettingStartedInfo);
        windows[1] = new WindowInfo("Editing Preferences", editingPreferencesInfo);
        windows[2] = new WindowInfo("Understanding Budget", understandingBudgetInfo);
        windows[3] = new WindowInfo("Locating Nutrition Info", locatingNutritionInfo);
        windows[4] = new WindowInfo("Features", featuresInfo);
    }

    /**
     * Handles the action event triggered when the "Getting Started" button is clicked.
     * Displays the Getting Started information window.
     * @param event the {@link ActionEvent} triggered by clicking the button.
     */
    @FXML
    public void onGettingStartedButtonClicked(ActionEvent event) {
        displayWindow(windows[0]);
    }

    /**
     * Handles the action event triggered when the "Editing Preferences" button is clicked.
     * Displays the Editing Preferences information window.
     * @param event the {@link ActionEvent} triggered by clicking the button
     */
    @FXML
    public void onEditingPreferencesButtonClicked(ActionEvent event) {
        displayWindow(windows[1]);
    }

    /**
     * Handles the action event triggered when the "Understanding Budget" button is clicked.
     * Displays the Understanding Budget information window.
     * @param event the {@link ActionEvent} triggered by clicking the button
     */
    @FXML
    public void onUnderstandingBudgetButtonClicked(ActionEvent event) {
        displayWindow(windows[2]);
    }

    /**
     * Handles the action event triggered when the "Locating Nutrition Info" button is clicked.
     * Displays the Locating Nutrition Info information window.
     * @param event the {@link ActionEvent} triggered by clicking the button
     */
    @FXML
    public void onLocatingNutritionInfoButtonClicked(ActionEvent event) {
        displayWindow(windows[3]);
    }

    /**
     * Handles the action event triggered when the "Features" button is clicked.
     * Displays the Features information window.
     * @param event the {@link ActionEvent} triggered by clicking the button
     */
    @FXML
    public void onFeaturesButtonClicked(ActionEvent event) {
        displayWindow(windows[4]);
    }

    /**
     * Handles the action event triggered when the close button inside the pop-up window is clicked.
     * Hides the information window and clears its text fields.
     * @param event the {@link ActionEvent} triggered by clicking the close button
     */
    @FXML
    public void onCloseWindowButtonClicked(ActionEvent event) {
        closeWindow();
    }

    /**
     * Prepares the pop-up window with the specified title and information text, and sets the container {@code windowVBox} to be visible.
     * @param windowInfo the {@link WindowInfo} object containing the title and body text to display
     */
    public void displayWindow(WindowInfo windowInfo) {
        titleLabel.setText(windowInfo.getTitle());
        infoText.setText(windowInfo.getInfo());
        if (windowVBox != null) {
            windowVBox.setVisible(true);
        }
    }

    /**
     * Hides the pop-up window container {@code windowVBox} and resets the title and body text to default strings.
     */
    public void closeWindow() {
        if (windowVBox != null) {
            windowVBox.setVisible(false);
        }
        titleLabel.setText("Title");
        infoText.setText("Info");
    }
}
