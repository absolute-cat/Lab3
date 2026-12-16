import java.time.LocalDate;

/**
 * Картка з обмеженням за кількістю поїздок: на 5 або на 10 поїздок.
 */
public class TripsCard extends TravelCard {
    private final int totalTrips;
    private int tripsLeft;

    public TripsCard(String id, CardCategory category, int trips) {
        super(id, category);
        if (trips != 5 && trips != 10) {
            throw new IllegalArgumentException("Картка може бути лише на 5 або на 10 поїздок");
        }
        this.totalTrips = trips;
        this.tripsLeft = trips;
    }

    public int getTripsLeft() {
        return tripsLeft;
    }

    @Override
    public PassResult check(LocalDate date) {
        return tripsLeft > 0 ? PassResult.ALLOWED : PassResult.NO_TRIPS;
    }

    @Override
    public void charge() {
        tripsLeft--;
    }

    @Override
    public String getKind() {
        return "на " + totalTrips + " поїздок";
    }

    @Override
    public String getState() {
        return "залишилось поїздок: " + tripsLeft;
    }
}
