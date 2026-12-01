package edu.utsa.cs3443.mealmarker;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.io.InputStream;

public class MealMarkerApplication extends Application {
    private static void loadBrandFonts() {
        String[] fontPaths = {
                "/fonts/Arsenal-Regular.ttf",
                "/fonts/Arsenal-Bold.ttf",
                "/fonts/LibreFranklin-Regular.ttf",
                "/fonts/LibreFranklin-Medium.ttf",
                "/fonts/LibreFranklin-SemiBold.ttf",
                "/fonts/LibreFranklin-Bold.ttf"
        };
        for (String path : fontPaths) {
            try (InputStream is = MealMarkerApplication.class.getResourceAsStream(path)) {
                if (is != null) {
                    Font.loadFont(is, 14);
                }
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    public void start(Stage stage) throws IOException {
        loadBrandFonts();
        FXMLLoader fxmlLoader = new FXMLLoader(MealMarkerApplication.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1280, 800);
        stage.setTitle("Meal Marker");
        stage.setMinWidth(1024);
        stage.setMinHeight(700);
        stage.setScene(scene);
        stage.show();
    }
}
