package matchtracker.model;

public final class CardEvent extends MatchEvent {

    private final CardColour colour;
    private final int shirtNumber;
    private final boolean secondYellow;
    private final String reason;

    public CardEvent(MatchTime time, Side side, String teamName, CardColour colour,
                     int shirtNumber, boolean secondYellow, String reason) {
        super(time, side, teamName);
        this.colour = colour;
        this.shirtNumber = shirtNumber;
        this.secondYellow = secondYellow;
        this.reason = reason;
    }

    public CardColour colour() {
        return colour;
    }

    public int shirtNumber() {
        return shirtNumber;
    }

    public boolean secondYellow() {
        return secondYellow;
    }

    @Override
    public String label() {
        return colour == CardColour.YELLOW ? "YELLOW" : "RED";
    }

    @Override
    public String detail() {
        String text = super.detail() + " #" + shirtNumber;
        if (secondYellow) {
            text += " (second yellow)";
        }
        if (!reason.isBlank()) {
            text += " - " + reason;
        }
        return text;
    }
}
