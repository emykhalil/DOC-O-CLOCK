
package finalproject.backend;

public class FixedDiscount implements DiscountStrategy {

    private final double amount;

    public FixedDiscount(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException(
                    "Fixed discount must be a valid non-negative amount.");
        }

        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    @Override
    public double apply(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException(
                    "Subtotal must be a valid non-negative amount.");
        }

        return Math.min(amount, subtotal);
    }

    @Override
    public String getName() {
        return "Fixed Discount";
    }
}
