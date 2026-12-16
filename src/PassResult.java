/**
 * Результат спроби проходу через турнікет.
 */
public enum PassResult {
    ALLOWED("Прохід дозволено"),
    UNREADABLE("Відмова: не вдалося зчитати картку"),
    EXPIRED("Відмова: термін дії картки минув"),
    NO_TRIPS("Відмова: на картці не залишилося поїздок"),
    NO_BALANCE("Відмова: недостатньо коштів на картці");

    private final String message;

    PassResult(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public boolean isAllowed() {
        return this == ALLOWED;
    }
}
