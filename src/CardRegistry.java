import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Система, в якій ведеться реєстр виданих карток. Дозволяє випустити картку
 * і знайти її за ідентифікатором (так турнікет "зчитує" картку).
 */
public class CardRegistry {
    private final Map<String, TravelCard> cards = new LinkedHashMap<>();
    private int nextNumber = 1;

    private String nextId() {
        return String.format("TC-%04d", nextNumber++);
    }

    public TravelCard issueTermCard(CardCategory category, TermCard.Term term, LocalDate issueDate) {
        return register(new TermCard(nextId(), category, term, issueDate));
    }

    public TravelCard issueTripsCard(CardCategory category, int trips) {
        return register(new TripsCard(nextId(), category, trips));
    }

    public StoredValueCard issueStoredValueCard(BigDecimal initialAmount) {
        StoredValueCard card = new StoredValueCard(nextId());
        if (initialAmount != null && initialAmount.signum() > 0) {
            card.topUp(initialAmount);
        }
        register(card);
        return card;
    }

    private <T extends TravelCard> T register(T card) {
        cards.put(card.getId(), card);
        return card;
    }

    /** Повертає картку або null, якщо картки з таким ідентифікатором немає в реєстрі. */
    public TravelCard find(String id) {
        return id == null ? null : cards.get(id.trim().toUpperCase());
    }

    public List<TravelCard> getAll() {
        return Collections.unmodifiableList(new ArrayList<>(cards.values()));
    }
}
