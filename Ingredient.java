/**
 * Enum predstavujúci jednotlivé ingrediencie, ich názvy a ich nákupné ceny - pre obchod.
 */
public enum Ingredient {
    DOUGH("Dough", 0.5),
    TOMATO("Tomato", 0.8),
    CHEESE("Cheese", 1.5),
    HAM("Ham", 2.0),
    SALAMI("Salami", 2.2),
    CORN("Corn", 0.8),
    BACON("Bacon", 1.8);

    private final String name;
    private final double price;

    /**
     * Konštruktor pre každú ingredienciu.
     * @param name určuje názov
     * @param price určuje cenu
     */
    Ingredient(String name, double price) {
        this.name = name;
        this.price = price;
    }

    /**
     * Vráti názov ingrediencie.
     * @return názov ingrediencie ako String
     */
    public String getName() {
        return this.name;
    }

    /**
     * Vráti cenu ingredienice.
     * @return cena ingrediencie ako double
     */
    public double getPrice() {
        return this.price;
    }
}