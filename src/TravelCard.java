import java.time.LocalDate;

/**
 * Проїзна картка. Дані зберігаються на самій картці:
 * унікальний ідентифікатор, категорія, а в підкласах — термін дії, кількість поїздок або баланс.
 */
public abstract class TravelCard {
    private final String id;
    private final CardCategory category;

    protected TravelCard(String id, CardCategory category) {
        this.id = id;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public CardCategory getCategory() {
        return category;
    }

    /** Перевіряє картку на вказану дату: повертає ALLOWED або причину відмови. */
    public abstract PassResult check(LocalDate date);

    /** Знімає одну поїздку (або вартість проїзду) з картки. Викликається лише після успішної перевірки. */
    public abstract void charge();

    /** Вид картки за умовами дії, наприклад "на місяць" чи "на 10 поїздок". */
    public abstract String getKind();

    /** Поточний стан картки для виводу: до якої дати діє, скільки поїздок чи коштів лишилось. */
    public abstract String getState();

    /** Повний тип картки — ключ для статистики турнікета. */
    public String getTypeName() {
        return category.getTitle() + ", " + getKind();
    }

    @Override
    public String toString() {
        return id + " | " + getTypeName() + " | " + getState();
    }
}
