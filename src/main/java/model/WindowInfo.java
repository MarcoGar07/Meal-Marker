package model;

/**
 * The WindowInfo class holds the information of a respective topic consisting of a title and body.
 * @author Mathew Kuttner
 */
public class WindowInfo {
    /** The title of the topic. */
    private final String title;

    /** The informational text of the topic. */
    private final String info;

    /**
     * Constructs a WindowInfo object with the specified title and body text.
     * @param title the title of the user guide topic
     * @param info the detailed informational text of the respective topic
     */
    public WindowInfo(String title, String info) {
        this.title = title;
        this.info = info;
    }

    /**
     * Retrieves the title of the topic.
     * @return String, the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Retrieves the informational text of the topic.
     * @return String, the body text
     */
    public String getInfo() {
        return info;
    }
}
