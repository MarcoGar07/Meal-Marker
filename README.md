# Meal-Marker

## Description

Meal Marker is a basic food planner for campus dining, which helps students plan their meals based on their budget. This app includes multiple meal options for various diets and allergies a student has. Meal Marker is designed to bring an easy way to count calories and track budget for UTSA students. This app is geared towards students who are struggling to organize funds for food, and those who have dietary restrictions. It is very well known that college students do not have the best spending habits, which is where Meal Marker will have the biggest impact. Not only does our app help with budgeting, but it also serves as a diet planner. There will be multiple food plans available that a student can select from which will take into consideration their different allergies, food preferences, and dietary restrictions.

### Key Features

- **Account Login, Registration & Recovery (`LoginController`, `CreateAccountController`, `ForgotPasswordController`):** Sign in with an existing account, register a new student account with duplicate username/student ID/email checks, or run email lookup on the Forgot Password screen.
- **Home Dashboard (`HomeController`):** Displays today's date, daily calorie and protein totals, remaining weekly budget synced with the Budget Planner, and a **Today's Meals** list with a modal to log meals (`BREAKFAST`, `LUNCH`, `DINNER`, `SNACK`) or remove logged items.
- **Weekly Budget & Nutrition Planner (`BudgetController`):** Loads campus menu items from `data/meals.csv`, filters options by the user's dietary preferences and allergens, tracks weekly spending against a weekly budget limit (default `$75.00`) with red over-budget alerts, and displays weekly calorie, protein, carb, fat, and sugar progress bars.
- **Profile & Preferences (`ProfileController`):** Update account information and toggle dietary preferences and allergens (`Gluten-free`, `Vegetarian`, `Vegan`, `Pescatarian`, `High protein`, `Eggs`, `Peanuts`, `Soy`, `Wheat`, `Fish`, `Shellfish`), saved to `data/users.csv`.
- **Interactive User Guide (`UserGuideController`):** Built-in help cards covering Getting Started, Editing Preferences, Understanding Budget, Locating Nutrition Info, and Features.

### Tech Stack

- **Language:** Java (JDK 24 / 25)
- **UI Framework:** JavaFX 21 (`javafx-controls`, `javafx-fxml`) + FXML & CSS (`styles.css`)
- **Build & Dependency Management:** Apache Maven (`pom.xml`)
- **Data Storage:** Local CSV datasets (`data/meals.csv`, `data/users.csv`)

---

## Names of All Contributors

- Marco Garcia
- Nathan Gibussa
- Michael Garcia
- Mathew Kuttner
- Kaden Zinnell

---

## Instructions

### Prerequisites

- **Java Development Kit (JDK):** Java 24 or newer (configured in `pom.xml` with source/target `24`; IntelliJ project configured with JDK 25).
- **IDE / Build Tool:** IntelliJ IDEA (recommended) with Maven support.
- **Internet Access:** Required on the first build so Maven can download JavaFX `21.0.6` and JUnit `5.12.1` dependencies. Once dependencies are cached, the application runs offline using local CSV files.

### Required Local Files

Ensure the `data/` folder is present at the repository root and your Run Configuration's working directory is set to the project root:

- `data/meals.csv` — Campus restaurant menu items, nutrition facts, allergens, and pricing (falls back to 6 built-in sample meals if missing).
- `data/users.csv` — User accounts, budget limits, and dietary preferences.
- Additional campus reference files in `data/`: `dining_hall_rates.csv`, `utsa_main_campus_location.csv`, and `coverage_reports.csv`.

### Setup & Running the Application

1. Clone the repository from GitHub:
   ```bash
   git clone <repository-url>
   cd Meal-Marker
   ```
2. Use the `main` branch for all testing:
   ```bash
   git checkout main
   ```
3. Open the `main` branch inside an IDE such as **IntelliJ IDEA** as a Maven project and let Maven finish syncing dependencies.
4. Verify **Project SDK** is set to **Java 24** or **Java 25** (`File > Project Structure > Project`) and confirm the Run Configuration's **Working Directory** is set to the repository root folder.
5. Run the main entry point:
    - `src/main/java/edu/utsa/cs3443/mealmarker/Launcher.java` (launches `MealMarkerApplication`).
6. On the Login screen, click **Create Account** to register a new user or sign in using an existing test account in `data/users.csv`:
    - **Username:** `Test` | **Password:** `1234`
    - **Username:** `Test2` | **Password:** `1234`

---

## Known Issues

- Accounts are not linked to UTSA accounts (credentials are stored locally in `data/users.csv` in plaintext).
- The forgot password option is 'proof of concept' and does not send emails to a student's UTSA email address.
- Could use an API to retrieve meal information instead of storing data in a csv file.
- **Session-Only Budget & Meal Plan State:** `BudgetController` stores `selectedMeals`, `Budget.spentAmount`, and Home's daily meal log in memory; logging out or restarting the app resets them.
- **No In-App Control to Edit Weekly Budget Limit:** `data/users.csv` has a `budget` column, but Create Account and Profile do not expose an input field to edit it (defaults to `$75.00` when `0.0`).
- **Placeholder Pricing for Unverified Campus Items:** Items in `data/meals.csv` without a verified `price_usd` or `historical_price_usd` default to `$5.99`.
- **Outdated `mainClass` in `pom.xml`:** `javafx-maven-plugin` still references `edu.utsa.cs3443.fall2026demoproject.MealMarkerApplication` instead of `edu.utsa.cs.mealmarker/edu.utsa.cs3443.mealmarker.MealMarkerApplication`, so run via IntelliJ (`Launcher.java`) rather than `mvn javafx:run` unless `pom.xml` is updated.
- **Relative Working Directory Requirement:** CSV files load via relative paths (`data/users.csv`, `data/meals.csv`), so running from outside the project root breaks login persistence and falls back to sample meals.
- **Placeholder Contact Info in User Guide:** The **Getting Started** dialog in `UserGuideController` displays placeholder support contact info (`(###) ###-####` and `support@example.com`).

---

## License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details. Bundled third-party dependencies (JavaFX under GPLv2 with Classpath Exception, JUnit 5 under EPL 2.0, and Google Fonts under the SIL Open Font License 1.1) remain subject to their respective licenses.
