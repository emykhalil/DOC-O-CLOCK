
package finalproject.backend;

public interface DiscountStrategy {

    double apply(double subtotal);
    String getName();


}
