import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Картка з обмеженням за терміном дії: на місяць або на 10 днів.
 * Кількість поїздок у межах терміну не обмежена.
 */
public class TermCard extends TravelCard {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public enum Term {
        MONTH("на місяць"),
        TEN_DAYS("на 10 днів");

        private final String title;

        Term(String title) {
            this.title = title;
        }

        public String getTitle() {
            return title;
        }

        /** Останній день дії картки, якщо вона видана в дату issueDate. */
        public LocalDate lastDay(LocalDate issueDate) {
            return this == MONTH ? issueDate.plusMonths(1).minusDays(1) : issueDate.plusDays(9);
        }
    }

    private final Term term;
    private final LocalDate validUntil;

    public TermCard(String id, CardCategory category, Term term, LocalDate issueDate) {
        super(id, category);
        this.term = term;
        this.validUntil = term.lastDay(issueDate);
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    @Override
    public PassResult check(LocalDate date) {
        return date.isAfter(validUntil) ? PassResult.EXPIRED : PassResult.ALLOWED;
    }

    @Override
    public void charge() {
        // поїздки за терміном не рахуються — нічого не знімаємо
    }

    @Override
    public String getKind() {
        return term.getTitle();
    }

    @Override
    public String getState() {
        return "діє до " + validUntil.format(FORMAT);
    }
}
