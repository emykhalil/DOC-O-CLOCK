package finalproject.backend;
public class Medication {

    private final String id;
    private final String name;
    private final String category;
    private int stock;
    private final int reorderLevel;
    private final double unitPrice;

    public Medication(String id, String name, String category, int stock, int reorderLevel, double unitPrice) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.stock = stock;
        this.reorderLevel = reorderLevel;
        this.unitPrice = unitPrice;
    }
    public void setStock(int stock){
        this.stock=stock;
    }
    public boolean isLowStock() {
        return stock <= reorderLevel;//this is the measure
    }
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getStock() {
        return stock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

}