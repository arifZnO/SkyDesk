public enum SeatClass {
    ECONOMY(1.0),
    BUSINESS(1.8),
    FIRST_CLASS(2.6);

    private final double priceMultiplier;

    SeatClass(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }
}
