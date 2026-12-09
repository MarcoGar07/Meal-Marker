package model;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Scanner;

/**
 * Represents a Meal Marker user account, including credentials, budget,
 * dietary preferences, CSV lookup, and salted SHA-256 password hashing.
 * @author, Marco Garcia
 */
public class User {

    /** Unique login username for the account. */
    private String username;

    /** University student identifier associated with the account. */
    private String studentID;

    /** Student email address for the account. */
    private String studentEmail;

    /** Stored password formatted as Base64-encoded salt and hash separated by a colon. */
    private String password;

    /** User budget amount for meal planning. */
    private double budget;

    /** List of selected dietary preferences or restrictions. */
    private ArrayList<String> userPreferences;

    /** Byte length of the random salt generated for each hashed password. */
    private static final int SALT_BYTES = 16;

    /**
     * Constructs a User with all account fields initialized.
     *
     * @param username        the login username
     * @param studentID       the student ID string
     * @param studentEmail    the student email address
     * @param password        the stored password string (typically a salted hash)
     * @param budget          the user budget amount
     * @param userPreferences the list of dietary preferences, or null to initialize an empty list
     */
    public User(String username, String studentID, String studentEmail, String password, double budget, ArrayList<String> userPreferences) {
        this.username = username;
        this.studentID = studentID;
        this.studentEmail = studentEmail;
        this.password = password;
        this.budget = budget;
        this.userPreferences = (userPreferences != null) ? userPreferences : new ArrayList<>();
    }

    /**
     * Constructs a User with default empty strings, zero budget, and an empty preferences list.
     */
    public User() {
        this.username = "";
        this.studentID = "";
        this.studentEmail = "";
        this.password = "";
        this.budget = 0.0;
        this.userPreferences = new ArrayList<>();
    }

    /**
     * Returns the account username.
     *
     * @return the username
     */
    public String getUsername() {
        return this.username;
    }

    /**
     * Returns the account student ID.
     *
     * @return the student ID
     */
    public String getStudentID() {
        return this.studentID;
    }

    /**
     * Returns the account student email address.
     *
     * @return the student email
     */
    public String getStudentEmail() {
        return this.studentEmail;
    }

    /**
     * Returns the stored password string.
     *
     * @return the password (or salted hash)
     */
    public String getPassword() {
        return this.password;
    }

    /**
     * Returns the user budget value.
     *
     * @return the budget
     */
    public double getBudget() {
        return this.budget;
    }

    /**
     * Returns the list of user dietary preferences.
     *
     * @return the ArrayList of preferences
     */
    public ArrayList<String> getPreferences() {
        return this.userPreferences;
    }

    /**
     * Updates the account username.
     *
     * @param username the new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Updates the account student ID.
     *
     * @param studentID the new student ID
     */
    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }

    /**
     * Updates the account student email address.
     *
     * @param studentEmail the new student email address
     */
    public void setStudentEmail(String studentEmail) {
        this.studentEmail = studentEmail;
    }

    /**
     * Updates the stored password value.
     *
     * @param password the new password string
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Updates the list of dietary preferences.
     *
     * @param preferences the new ArrayList of preferences
     */
    public void setUserPreferences(ArrayList<String> preferences) {
        this.userPreferences = preferences;
    }

    /**
     * Updates the user budget value.
     *
     * @param budget the new budget amount
     */
    public void setBudget(double budget) {
        this.budget = budget;
    }

    /**
     * Searches data/users.csv for a matching username and verifies the candidate password
     * against the stored salted hash.
     *
     * @param username the username to authenticate
     * @param password the plain-text candidate password to verify
     * @return a populated User if credentials match, or null if not found or invalid
     */
    public static User lookForUser(String username, String password) {
        try (Scanner scanner = new Scanner(new File("data/users.csv"))) {
            if (scanner.hasNextLine()) {
                scanner.nextLine(); // Skip the header line!
            }
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = line.split(",");
                if (fields.length > 3 && fields[0].equals(username) && verifyFunction(password, fields[3])) {
                    ArrayList<String> preferencesTemp = new ArrayList<>();
                    for (int i = 5; i < fields.length; i++) {
                        preferencesTemp.add(fields[i]);
                    }

                    return new User(fields[0], fields[1], fields[2], fields[3], Double.parseDouble(fields[4]), preferencesTemp);
                }
            }
        } catch (Exception e) {
            System.out.println("No user file found or error reading: " + e.getMessage());
        }
        return null;
    }

    /**
     * Generates a random salt and computes a salted SHA-256 password hash formatted as
     * base64(salt):base64(hash).
     *
     * @param password the plain-text password to hash; must not be null
     * @return the colon-separated Base64 salt and hash string
     * @throws IllegalArgumentException if password is null
     */
    public static String hashFunction(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);

        byte[] hash = sha256(salt, password);
        return Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifies a candidate password against a stored base64(salt):base64(hash) string
     * using constant-time byte array comparison.
     *
     * @param password   the plain-text candidate password to check
     * @param storedHash the stored salt and hash string
     * @return true if the password matches the stored hash; false otherwise
     */
    public static boolean verifyFunction(String password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }
        String[] parts = storedHash.split(":");
        if (parts.length != 2) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
            byte[] actualHash = sha256(salt, password);

            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Computes a SHA-256 digest over the given salt bytes followed by the UTF-8
     * bytes of the password.
     *
     * @param salt     the cryptographic salt bytes
     * @param password the plain-text password
     * @return the resulting SHA-256 hash bytes
     * @throws IllegalStateException if SHA-256 is unavailable in the runtime
     */
    private static byte[] sha256(byte[] salt, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(salt);
            return digest.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }

    /**
     * Formats this User's fields as a comma-separated string.
     *
     * @return a string representation of the user fields
     */
    @Override
    public String toString() {
        return String.format("%s,%s,%s,%s,%f,%s",
                this.username, this.studentID, this.studentEmail, this.password, this.budget, this.userPreferences);
    }
}