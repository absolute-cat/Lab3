/**
 * Категорія власника проїзної картки.
 */
public enum CardCategory {
    SCHOOL("Учнівська"),
    STUDENT("Студентська"),
    REGULAR("Звичайна");

    private final String title;

    CardCategory(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
