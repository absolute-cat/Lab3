import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Накопичувальна картка: поповнюється на певну суму, з якої при кожній поїздці
 * знімається вартість проїзду. Може бути лише звичайною, терміну дії не має.
 */
public class StoredValueCard extends TravelCard {
    public static final BigDecimal FARE = new BigDecimal("8.00");

    private BigDecimal balance = BigDecimal.ZERO.setScale(2);

    public StoredValueCard(String id) {
        super(id, CardCategory.REGULAR);
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void topUp(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Сума поповнення має бути додатною");
        }
        balance = balance.add(amount);
    }

    @Override
    public PassResult check(LocalDate date) {
        return balance.compareTo(FARE) >= 0 ? PassResult.ALLOWED : PassResult.NO_BALANCE;
    }

    @Override
    public void charge() {
        balance = balance.subtract(FARE);
    }

    @Override
    public String getKind() {
        return "накопичувальна";
    }

    @Override
    public String getTypeName() {
        return "Накопичувальна";
    }

    @Override
    public String getState() {
        return "баланс: " + balance + " грн";
    }
}
