import java.awt.Color;

/**
 * Objekt objednávky, ktorý si sám stráži svoju cenu, čas prípravy a meškanie podľa aktuálneho eventu. Taktiež zabezpečuje nastavovanie farieb
 * pre rôzne hodnoty vzhľadom na eventy pre GUI. 
 */
public class Order {
    private Customer customer;
    private PizzaType[] pizzas;
    private double totalPrice;
    private int daysWaiting;

    /**
     * Konštruktor pre každú objednávku. Každá objednávka obsahuje zákazníka, zoznam pízz, vypočítanú celkovú sumu a inicializuje počet dní čakania na 0.
     * @param customer objekt zákazníka
     * @param pizzas pole pízz v objednávke
     */
    public Order(Customer customer, PizzaType[] pizzas) {
        this.customer = customer;
        this.pizzas = pizzas;
        this.daysWaiting = 0;
        this.totalPrice = this.calculateTotal();
    }

    /**
     * Metóda na výpočet finálnej sumy objednávky podľa aktuálneho eventu.
     * @param event aktuálny event v hre
     * @return finálna cena po započítaní bonusov
     */
    public double getFinalPrice(GameEvent event) {
        double finalPrice = this.totalPrice;
        if (event == GameEvent.VIP_GUEST) {
            finalPrice += (this.pizzas.length * 5.0);
        }
        return finalPrice;
    }

    /**
     * Vráti farbu pre cenu na základe aktuálneho eventu.
     * @param event aktuálny event v hre
     * @return farba textu ceny pre GUI
     */
    public Color getPriceColor(GameEvent event) {
        if (event == GameEvent.VIP_GUEST) {
            return new Color(0, 120, 0); 
        }
        return Color.BLACK;
    }

    /**
     * Vracia konečný čas na prípravu ovplyvnený hernými eventmi.
     * @param event aktuálny event v hre
     * @return celkový čas na prípravu v minútach
     */
    public int getFinalPrepTime(GameEvent event) {
        int time = this.pizzas.length * 30;
        if (event == GameEvent.POWER_OUTAGE) {
            time *= 2;
        } else if (event == GameEvent.EQUIPMENT_UPGRADE) {
            time -= (this.pizzas.length * 10);
        }
        return time;
    }

    /**
     * Vráti farbu pre čas na prípravu podľa toho, či bol zmenený eventom.
     * @param event aktuálny event v hre
     * @return farba textu času pre GUI
     */
    public Color getTimeColor(GameEvent event) {
        if (event == GameEvent.POWER_OUTAGE) {
            return Color.RED;
        } else if (event == GameEvent.EQUIPMENT_UPGRADE) {
            return new Color(0, 150, 0);
        }
        return Color.BLACK;
    }

    /**
     * Vráti textový status objednávky podľa toho, či mešká.
     * @return textový tag či je objednávka nová alebo mešká
     */
    public String getStatusText() {
        if (this.daysWaiting > 0) {
            return "[LATE]";
        }
        return "[NEW]";
    }

    /**
     * Vráti farbu pre text o statuse
     * @return červená pre meškanie, zelená pre novú objednávku
     */
    public Color getStatusColor() {
        if (this.daysWaiting > 0) {
            return Color.RED;
        } 
        return new Color(0, 150, 0);
    }

    /**
     * Vráti textový prehľad všetkých pízz v objednávke oddelených čiarkou.
     * @return zoznam pízz ako String
     */
    public String getPizzaSummary() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.pizzas.length; i++) {
            sb.append(this.pizzas[i].getName());
            if (i < this.pizzas.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    /**
     * Vráti naformátované detaily zákazníka a jeho pízz.
     * @return formátovaný String pre zobrazenie v GUI
     */
    public String getFullDetailsText() {
        return String.format("%-12s | %s", this.customer.getName(), this.getPizzaSummary());
    }

    /**
     * zvýši počet dní koľko objednávka čaká
     */
    public void increaseWaitingDays() { 
        this.daysWaiting++; 
    }

    /**
     * Vráti koľko dní objednávka čaká
     * @return počet dní ako int
     */
    public int getDaysWaiting() { 
        return this.daysWaiting; 
    }
    
    /**
     * Vráti zákazníka k danej objednávke
     * @return zákazník 
     */
    public Customer getCustomer() { 
        return this.customer; 
    }
    
    /**
     * Vráti zoznam pízz v objednávke
     * @return zoznam pízz ako pole
     */
    public PizzaType[] getPizzas() { 
        return this.pizzas; 
    }
    
    /**
     * Vráti celkovú sumu pre objednávku
     * @return cena ako double
     */
    public double getTotalPrice() { 
        return this.totalPrice; 
    }
    
    private double calculateTotal() {
        double sum = 0;
        for (PizzaType p : this.pizzas) {
            sum += p.calculatePrice();
        }
        return Math.round(sum * 10.0) / 10.0;
    }
}