
package finalproject.backend;

public class PercentageDiscount implements DiscountStrategy {

    private final double percentage;

    public PercentageDiscount(double percentage) {
        if (!Double.isFinite(percentage)
                || percentage < 0
                || percentage > 100) {

            throw new IllegalArgumentException(
                    "Discount percentage must be between 0 and 100.");
        }

        this.percentage = percentage;
    }

    public double getPercentage() {
        return percentage;
    }

    @Override
    public double apply(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException(
                    "Subtotal must be a valid non-negative amount.");
        }

        return subtotal * percentage / 100.0;
    }

    @Override
    public String getName() {
        return "Percentage Discount";
    }
}
