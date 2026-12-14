/*
 * Koncepty eventov boli navrhnuté pomocou AI, ale všetky hodnoty, multiplikátory, herné efekty a kód boli napísané mnou.
 */

/**
 * Enum pre herné udalosti, ktoré ovplyvňujú ceny, objednávky, financie alebo čas. "Weight" určuje, aká je šanca pre danú udalosť byť zvolenou.
 */
public enum GameEvent {
    NORMAL("Normal Day", "Business as usual.", 1.0, 0, 0, 40),
    TOMATO_CRISIS("Tomato Crisis", "Tomatoes are expensive!", 2.5, 0, 0, 10),
    BULK_DISCOUNT("Supplier Sale", "Shop is 20% cheaper!", 0.8, 0, 0, 10),
    HEALTH_INSPECTION("Health Inspection", "Mandatory fee -20€.", 1.0, 0, 20.0, 8),
    POWER_OUTAGE("Power Outage", "Ovens are slow! (2x prep time)", 1.0, -2, 0, 8),
    VIP_GUEST("VIP Guest", "Celebrity in town! (More orders, but +5€ tip per pizza)", 1.0, 5, 0, 8),
    RAT_PROBLEM("Rats!", "Rats ate random parts of your stock!", 1.0, 0, 0, 8),
    RAINY_DAY("Rainy Day", "People stay home. (Fewer orders)", 1.0, -4, 0, 10),
    FOOD_EXPO("Food Expo", "Pizza is trending! (More orders)", 1.0, 6, 0, 10),
    TAX_SEASON("Tax Season", "Annual taxes -50€.", 1.0, 0, 50.0, 5),
    EQUIPMENT_UPGRADE("Equipment Upgrade", "Ovens are fast! (Prep time -10 min for each pizza)", 1.0, 0, 0, 7),
    BURGLARY("Burglary", "Someone stole 30€ from the register!", 1.0, 0, 30.0, 3);

    private final String name;
    private final String description;
    private final double priceMult;
    private final int orderMod;
    private final double cashFine;
    private final int weight;

    /**
     * Konštruktor pre každý event.
     * @param name určuje názov
     * @param description určuje popisok
     * @param priceMult určuje cenový multiplikátor, teda o aký násobok sa zvýši cena
     * @param orderMod určuje, o koľko objednávok bude viac / menej
     * @param cashFine určuje jednorázovú pokutu, ktorá sa ztiahne z účtu.
     * @param weight určuje váhu - čím vyššia, tým väčšia šanca že sa vytiahne daný event
     */
    GameEvent(String name, String description, double priceMult, int orderMod, double cashFine, int weight) {
        this.name = name;
        this.description = description;
        this.priceMult = priceMult;
        this.orderMod = orderMod;
        this.cashFine = cashFine;
        this.weight = weight;
    }

    /**
     * Vracia iba názov eventu. 
     * @return názov ako String
     */
    public String getName() {
        return this.name;
    }
    
    /**
     * Vracia názov + popisok eventu. 
     * @return názov a popis ako String
     */
    public String getFullName() {
        return this.name + ": " + this.description;
    }

    /**
     * Vracia hodnotu, o akú sa mení cena pri danom evente.
     * @return cenový "multiplier" ako double.
     */
    public double getPriceMultiplier() {
        return this.priceMult;
    }

    /**
     * Vracia hodnotu, ako sa mení počet objedávok. 
     * @return hodnota, o koľko bude viac objednávok ako int.
     */
    public int getOrderModifier() {
        return this.orderMod;
    }

    /**
     * Vracia hodnotu peňažnej straty z daného eventu - jednorázová pokuta.
     * @return pokuta ako double
     */
    public double getCashFine() {
        return this.cashFine;
    }

    /**
     * Vracia váhu daného eventu - akú má šancu na vybratie.
     * @return váha ako int
     */
    public int getWeight() {
        return this.weight;
    }
}