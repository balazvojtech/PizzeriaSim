import java.util.ArrayList;
import java.util.Random;

/**
 * Logika pizzerie - správa financií (zisku), objednávok a skladu. Taktiež drží vlastné menu - uložený zoznam pízz. Obsahuje aj metódu, ktorá robí 
 * "nočné čistenie" v pizzerii - posúvanie objednávok, pokuta za nesplnené ... .
 */
public class Pizzeria {
    private Inventory inventory;
    private ArrayList<Order> activeOrders; 
    private ArrayList<PizzaType> menu;
    private double income;
    private Random random;

    /**
     * Konštruktor pre pizzeriu, ktorá obsahuje svoje menu, sklad, objednávky a financie.
     * @param customMenu parameter, ktorý vkladá do pizzerie vlastné menu.
     */
    public Pizzeria(ArrayList<PizzaType> customMenu) {
        this.menu = customMenu;
        this.inventory = new Inventory();
        this.activeOrders = new ArrayList<>();
        this.income = 150.0;
        this.random = new Random();
        this.initializeInventory();
    }

    /**
     * Vygeneruje náhodné objednávky z dostupného menu, pričom maximálny počet pízz na objednávku je 3. Ku každej objednávke vytvorí aj zákazníka.
     * @param count určuje, koľko objednávok sa má vytvoriť.
     */
    public void generateOrders(int count) {
        for (int i = 0; i < count; i++) {
            Customer cust = new Customer(); 
            int pocetPizz = this.random.nextInt(3) + 1;
            PizzaType[] orderedPizzas = new PizzaType[pocetPizz];
            
            for (int j = 0; j < pocetPizz; j++) {
                orderedPizzas[j] = this.menu.get(this.random.nextInt(this.menu.size()));
            }
            this.activeOrders.add(new Order(cust, orderedPizzas));
        }
    }

    /**
     * Spracuje vybavenie objednávky na danom indexe. Najprv vždy skontroluje, či sú dostupné ingrediencie, a ak sa v sklade 
     * nachádzajú všetky potrebe prísady, objednávku vybavý - vymaže zo zoznamu objednávok, odčíta čas a suroviny zo skladu a pripočíta peniaze.
     * @param index určuje, na ktorom indexe sa má objednávka vybaviť.
     * @return správa o tom, či sa objednávka splnila, a ak nie tak vráti aj ktorá ingrediencia chýba ako String
     */
    public String fulfillOrder(int index) {
        Order order = this.activeOrders.get(index);
        String missing = this.inventory.checkAvailability(order.getPizzas());
        
        if (missing != null) {
            return "ERROR: Missing " + missing;
        }

        for (PizzaType pizza : order.getPizzas()) {
            for (Ingredient ing : pizza.getIngredients()) {
                this.inventory.removeOneItem(ing);
            }
        }
        
        this.income += order.getTotalPrice();
        this.income = Math.round(this.income * 10.0) / 10.0;
        this.activeOrders.remove(index);
        return "CONGRATS: You earned " + order.getTotalPrice() + " eur.";
    }
    
    /**
     * Nočné čistenie - nevybavené objednávky z daného dňa presúva do ďalšieho so statusom "mešká", a ak sa presúvajú objednávky so statusom
     * "mešká" do ďalšieho dňa, tak zákazník odíde nahnevaný a odoberajú sa peniaze za danú objednávku.
     */
    public void nightCleanup() {
        ArrayList<Order> nextDayOrders = new ArrayList<>();
        for (Order order : this.activeOrders) {
            if (order.getDaysWaiting() >= 1) {
                this.income -= order.getTotalPrice();
            } else {
                order.increaseWaitingDays();
                nextDayOrders.add(order);
            }
        }
        this.income = Math.round(this.income * 10.0) / 10.0;
        this.activeOrders = nextDayOrders;
    }

    /**
     * Nákup ingrediencie - skontroluje, či máme dosť peňazí, a ak áno tak odčíta danú sumu a pričíta ingrediencie do skladu.
     * @param ing určuje, ktorá ingrediencia sa kontroluje.
     * @param amount určuje množstvo, ktoré sa nakupuje.
     * @return či sa podarilo uskutočniť nákup ako boolean
     */
    public boolean buyIngredient(Ingredient ing, int amount, double actualPrice) {
        double cost = actualPrice * amount;
        if (this.income >= cost) {
            this.income -= cost;
            this.income = Math.round(this.income * 10.0) / 10.0; 
            this.inventory.addItems(ing, amount);
            return true;
        }
        return false;
    }
    
    /**
     * Metóda na pridanie sumy do zisku.
     * @param amount vyjadruje hodnotu akú chceme pridať
     */
    public void addIncome(double amount) {
        this.income += amount;
        this.income = Math.round(this.income * 10.0) / 10.0;
    }
    
    /**
     * Vracia inventár/sklad.
     * @return inventár
     */
    public Inventory getInventory() { 
        return this.inventory; 
    }
    
    /**
     * Vracia aktívne objednávky, ktoré čakajú kým budú vybavené.
     * @return ArrayList so všetkými objednávkami
     */
    public ArrayList<Order> getActiveOrders() { 
        return this.activeOrders; 
    }
    
    /**
     * Vracia aktuálny stav financií.
     * @return stav financií ako double
     */
    public double getIncome() { 
        return this.income; 
    }
        
    /**
     * Vracia zoznam Pízz z aktuálneho Menu.
     * @return Menu ako ArrayList
     */
    public ArrayList<PizzaType> getMenu() { 
        return this.menu; 
    }
    
    private void initializeInventory() {
        for (Ingredient ing : Ingredient.values()) {
            this.inventory.addItems(ing, 15);
        }
    }
}