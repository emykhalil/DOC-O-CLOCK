
package finalproject.backend;

public class NoDiscount implements DiscountStrategy {

    @Override
    public double apply(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException(
                    "Subtotal must be a valid non-negative amount.");
        }

        return 0.0;
    }

    @Override
    public String getName() {
        return "No Discount";
    }
}
