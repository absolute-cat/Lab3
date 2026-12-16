import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Консольна програма: модель турнікету швидкісного трамваю.
 * Меню дозволяє випускати картки, поповнювати накопичувальні, проходити через турнікет
 * і переглядати облік дозволів та відмов.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    private static final PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final CardRegistry registry = new CardRegistry();
    private static final Turnstile turnstile = new Turnstile(registry);
    // Поточна дата турнікета; її можна змінити, щоб перевірити закінчення терміну дії карток
    private static LocalDate today = LocalDate.now();

    public static void main(String[] args) {
        while (true) {
            out.println();
            out.println("===== Турнікет швидкісного трамваю =====  (дата: " + today.format(DATE_FORMAT) + ")");
            out.println("1 - Випустити проїзну картку");
            out.println("2 - Поповнити накопичувальну картку");
            out.println("3 - Пройти через турнікет");
            out.println("4 - Показати всі картки");
            out.println("5 - Сумарна статистика проходів");
            out.println("6 - Статистика за типами карток");
            out.println("7 - Змінити поточну дату");
            out.println("8 - Демонстрація (випустити тестові картки і пройти.)");
            out.println("0 - Вихід");
            int choice = readInt("Ваш вибір: ", 0, 8);
            switch (choice) {
                case 1 -> issueCard();
                case 2 -> topUp();
                case 3 -> pass();
                case 4 -> showCards();
                case 5 -> showTotalStats();
                case 6 -> showStatsByType();
                case 7 -> changeDate();
                case 8 -> demo();
                case 0 -> {
                    out.println("До побачення!");
                    return;
                }
                default -> { }
            }
        }
    }

    private static void issueCard() {
        out.println("\nВид картки: 1 - за терміном дії, 2 - за кількістю поїздок, 3 - накопичувальна");
        int kind = readInt("Ваш вибір: ", 1, 3);
        TravelCard card;
        if (kind == 3) {
            BigDecimal amount = readAmount("Сума початкового поповнення, грн (0 - без поповнення): ", true);
            card = registry.issueStoredValueCard(amount);
        } else {
            out.println("Категорія: 1 - учнівська, 2 - студентська, 3 - звичайна");
            CardCategory category = CardCategory.values()[readInt("Ваш вибір: ", 1, 3) - 1];
            if (kind == 1) {
                out.println("Термін: 1 - на місяць, 2 - на 10 днів");
                TermCard.Term term = TermCard.Term.values()[readInt("Ваш вибір: ", 1, 2) - 1];
                card = registry.issueTermCard(category, term, today);
            } else {
                out.println("Кількість поїздок: 1 - на 5, 2 - на 10");
                int trips = readInt("Ваш вибір: ", 1, 2) == 1 ? 5 : 10;
                card = registry.issueTripsCard(category, trips);
            }
        }
        out.println("Картку випущено: " + card);
    }

    private static void topUp() {
        TravelCard card = registry.find(readLine("ID накопичувальної картки: "));
        if (!(card instanceof StoredValueCard storedCard)) {
            out.println("Накопичувальну картку з таким ID не знайдено.");
            return;
        }
        storedCard.topUp(readAmount("Сума поповнення, грн: ", false));
        out.println("Картку поповнено: " + storedCard);
    }

    private static void pass() {
        String id = readLine("Прикладіть картку (введіть ID): ");
        PassResult result = turnstile.pass(id, today);
        out.println(result.getMessage());
        TravelCard card = registry.find(id);
        if (card != null) {
            out.println("Стан картки: " + card.getState());
        }
    }

    private static void showCards() {
        out.println("\n--- Видані картки ---");
        List<TravelCard> cards = registry.getAll();
        if (cards.isEmpty()) {
            out.println("Ще не видано жодної картки.");
            return;
        }
        cards.forEach(c -> out.println(c));
    }

    private static void showTotalStats() {
        Turnstile.Stats s = turnstile.getTotalStats();
        out.println("\n--- Сумарна статистика ---");
        out.println("Усього спроб: " + s.getTotal() + ", дозволено: " + s.getAllowed()
                + ", відмовлено: " + s.getDenied());
    }

    private static void showStatsByType() {
        out.println("\n--- Статистика за типами карток ---");
        Map<String, Turnstile.Stats> stats = turnstile.getStatsByType();
        if (stats.isEmpty()) {
            out.println("Проходів ще не було.");
            return;
        }
        out.printf("%-36s %10s %10s%n", "Тип картки", "Дозволено", "Відмовлено");
        stats.forEach((type, s) -> out.printf("%-36s %10d %10d%n", type, s.getAllowed(), s.getDenied()));
    }

    private static void changeDate() {
        while (true) {
            String input = readLine("Нова дата (дд.мм.рррр): ");
            try {
                today = LocalDate.parse(input, DATE_FORMAT);
                out.println("Поточну дату змінено на " + today.format(DATE_FORMAT));
                return;
            } catch (DateTimeParseException e) {
                out.println("Помилка: некоректна дата. Спробуйте ще раз.");
            }
        }
    }

    /** Випускає по одній картці кожного виду і показує різні результати проходу. */
    private static void demo() {
        out.println("\n--- Демонстрація ---");
        TravelCard month = registry.issueTermCard(CardCategory.STUDENT, TermCard.Term.MONTH, today);
        TravelCard tenDays = registry.issueTermCard(CardCategory.SCHOOL, TermCard.Term.TEN_DAYS, today.minusDays(15));
        TravelCard five = registry.issueTripsCard(CardCategory.REGULAR, 5);
        TravelCard ten = registry.issueTripsCard(CardCategory.STUDENT, 10);
        StoredValueCard stored = registry.issueStoredValueCard(new BigDecimal("20.00"));
        showCards();

        out.println("\nПроходи:");
        demoPass(month.getId());      // дозволено
        demoPass(tenDays.getId());    // прострочена
        for (int i = 0; i < 6; i++) {  // 5 дозволів, 6-й — відмова
            demoPass(five.getId());
        }
        demoPass(ten.getId());        // дозволено
        for (int i = 0; i < 3; i++) {  // 20 грн: 2 поїздки по 8 грн, 3-тя — відмова
            demoPass(stored.getId());
        }
        demoPass("TC-9999");          // не зчитано
        showTotalStats();
        showStatsByType();
    }

    private static void demoPass(String id) {
        PassResult result = turnstile.pass(id, today);
        TravelCard card = registry.find(id);
        out.println(id + " -> " + result.getMessage() + (card != null ? " (" + card.getState() + ")" : ""));
    }

    // ---------- введення з перевіркою ----------

    private static String readLine(String prompt) {
        out.print(prompt);
        if (!scanner.hasNextLine()) {
            out.println("\nВведення завершено.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            String input = readLine(prompt);
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // повідомлення нижче
            }
            out.println("Помилка: введіть число від " + min + " до " + max + ".");
        }
    }

    private static BigDecimal readAmount(String prompt, boolean allowZero) {
        while (true) {
            String input = readLine(prompt).replace(',', '.');
            try {
                BigDecimal value = new BigDecimal(input).setScale(2);
                if (value.signum() > 0 || (allowZero && value.signum() == 0)) {
                    return value;
                }
            } catch (NumberFormatException | ArithmeticException ignored) {
                // повідомлення нижче
            }
            out.println("Помилка: введіть додатну суму (до 2 знаків після коми).");
        }
    }
}
