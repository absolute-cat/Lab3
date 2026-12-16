import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * Вбудований процесор турнікету: зчитує картку, перевіряє її, знімає поїздку
 * і веде облік дозволів та відмов (сумарно і за типами карток).
 */
public class Turnstile {
    /** Лічильники дозволів і відмов. */
    public static class Stats {
        private int allowed;
        private int denied;

        void add(boolean isAllowed) {
            if (isAllowed) {
                allowed++;
            } else {
                denied++;
            }
        }

        public int getAllowed() {
            return allowed;
        }

        public int getDenied() {
            return denied;
        }

        public int getTotal() {
            return allowed + denied;
        }
    }

    public static final String UNREADABLE_TYPE = "Не зчитано";

    private final CardRegistry registry;
    private final Stats total = new Stats();
    private final Map<String, Stats> byType = new TreeMap<>();

    public Turnstile(CardRegistry registry) {
        this.registry = registry;
    }

    /**
     * Спроба проходу з карткою cardId на дату date.
     * Якщо картку не вдалося зчитати, прострочена або без кредитів — відмова,
     * інакше з картки знімається одна поїздка і прохід дозволяється.
     */
    public PassResult pass(String cardId, LocalDate date) {
        TravelCard card = registry.find(cardId);
        PassResult result = card == null ? PassResult.UNREADABLE : card.check(date);
        if (result.isAllowed()) {
            card.charge();
        }
        String type = card == null ? UNREADABLE_TYPE : card.getTypeName();
        total.add(result.isAllowed());
        byType.computeIfAbsent(type, k -> new Stats()).add(result.isAllowed());
        return result;
    }

    /** 1) Сумарні дані. */
    public Stats getTotalStats() {
        return total;
    }

    /** 2) Дані, розбиті за типами проїзних карток. */
    public Map<String, Stats> getStatsByType() {
        return Collections.unmodifiableMap(byType);
    }
}
