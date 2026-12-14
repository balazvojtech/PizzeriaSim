import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JCheckBox;
import java.awt.GridLayout;

/**
 * Táto trieda poháňa celú hru od počiatočného nastavovania menu a nákupov až po vybavovanie objednávok a riešenie nečakaných udalostí, ktoré pizzeriu 
 * počas dňa postihnú - eventov. Obsahujeh hlavné parametre hry ako počet dní, čas, nákupné dni atď. 
 */
public class Game {
    
    private static final int TOTAL_DAYS = 10;
    private static final int START_TIME = 420;
    private static final int SHOP_INTERVAL = 3;
    private static final int MIN_ORDERS = 6;
    private static final int MAX_ORDERS_BONUS = 4;
    
    private int currentDay;
    private int dayTimeLeft; 
    private Pizzeria pizzeria;
    private PizzeriaGUI pizzeriaGUI;
    private EventManager eventManager = new EventManager();

    /**
     * Konštruktor pre Hru, ktorý spúšťa pizzeriu a GUI + vytváranie menu (pízz) na začiatku.
     */
    public Game() {
        ArrayList<PizzaType> customMenu = this.setupMenu(); 
        this.pizzeria = new Pizzeria(customMenu);
        this.pizzeriaGUI = new PizzeriaGUI(this); 
    }

    /**
     * Spustí hru, nastaví počiatočné hodnoty a vygeneruje prvé objednávky.
     */
    public void start() {
        this.currentDay = 1;
        this.dayTimeLeft = START_TIME;
        
        int ordersCount = MIN_ORDERS + (int)(Math.random() * MAX_ORDERS_BONUS);
        this.pizzeria.generateOrders(ordersCount);
        
        this.updateGUI("Welcome in Pizzeria! Today is day " + this.currentDay + ".", false);
    }
    
    /**
     * Spracuje kliknutie na tlačidlo vybavenia objednávky.
     * @param index určuje, ktorú objednávku vybavujeme
     */
    public void handleFulfillOrder(int index) {
        ArrayList<Order> aktivneObjednavky = this.pizzeria.getActiveOrders(); 
        
        if (index >= 0 && index < aktivneObjednavky.size()) {
            Order order = aktivneObjednavky.get(index);
            GameEvent ev = this.eventManager.getCurrentEvent();
            int prepTime = order.getFinalPrepTime(ev);
            if (this.dayTimeLeft >= prepTime) {
                String result = this.pizzeria.fulfillOrder(index);
                boolean success = result.startsWith("CONGRATS"); 
                
                if (success) {
                    this.dayTimeLeft -= prepTime;
                    if (ev == GameEvent.VIP_GUEST) {
                        double bonus = order.getPizzas().length * 5.0;
                        this.pizzeria.addIncome(bonus);
                        result += " (+ VIP Bonus " + bonus + "€)";
                    }
                }
                this.updateGUI(result, !success); 
            } else {
                this.updateGUI("NOT ENOUGH TIME FOR THIS!", true);
            }
        }
    }
    
    /**
     * Zabezpečuje, kedy je obchod otvorený a volá obchodné okno ak hráč vstupuje do obchodu.
     */
    public void handleShopEntry() {
        boolean shopOpen = ((this.currentDay - 1) % SHOP_INTERVAL == 0);
        if (shopOpen) {
            Ingredient[] allIngs = Ingredient.values();
            this.pizzeriaGUI.showShopDialog(this.pizzeria.getIncome(), this.pizzeria.getInventory(), allIngs);
        } else {
            this.updateGUI("SHOP IS CLOSED TODAY!", true);
        }
    }
    
    /**
     * Táto metóda vykoná samotný zápis nákupu do systému. Volá sa až po tom, čo Shop overil, že hráč na to má.
     * @param ing rieši ktorú ingredienciu kupujeme
     * @param amount rieši množstvo ktoré kupujeme
     * @param totalCost preberá celkovú sumu a odčítava ju
     */
    public void executePurchase(Ingredient ing, int amount, double totalCost) {
        this.pizzeria.addIncome(-totalCost);
        for (int i = 0; i < amount; i++) {
            this.pizzeria.getInventory().addItems(ing, 1); 
        }
        this.updateGUI(null, false); 
    }

    /**
     * Koniec dňa a príprava na nový deň.
     */
    public void handleEndDay() {
        this.pizzeria.nightCleanup();
        this.dayTimeLeft = START_TIME; 
    
        this.currentDay++;
        if (this.currentDay > TOTAL_DAYS) {
            JOptionPane.showMessageDialog(null, "Final cash: " + this.pizzeria.getIncome() + " €", "GAME OVER", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);
            return;
        }
        
        this.eventManager.generateEvent();
        GameEvent event = this.eventManager.getCurrentEvent();
        
        if (event.getCashFine() > 0) {
            this.pizzeria.addIncome(-event.getCashFine());
        }
        
        if (event == GameEvent.RAT_PROBLEM) {
            this.applyRatEffect();
        }
    
        int baseOrders = MIN_ORDERS + (int)(Math.random() * MAX_ORDERS_BONUS);
        int finalOrders = Math.max(1, baseOrders + event.getOrderModifier());
        this.pizzeria.generateOrders(finalOrders);
        
        this.updateGUI("New day begins! Event: " + event.getName(), false);
    }  
    
    /**
     * Metóda na nákup dodatočného času -> 60 mínut za 60 eur. 
     */
    public void handleBuyTime() {
        double cost = 60.0; 
        if (this.pizzeria.getIncome() >= cost) {
            this.pizzeria.addIncome(-cost);
            this.dayTimeLeft += 60;
            this.updateGUI("Bought 60 minutes of overtime for " + cost + "€", false);
        } else {
            this.updateGUI("Not enough money for overtime!", true);
        }
    }
    
    /**
     * Vracia eventManagera
     * @return eventManager
     */
    public EventManager getEventManager() {
        return this.eventManager;
    }
    
    /**
     * Vracia aktuálny deň
     * @return aktuálny deň ako int
     */
    public int getCurrentDay() { 
        return this.currentDay; 
    }
    
    /**
     * Vracia Pizzeriu. 
     * @return Pizzeria
     */
    public Pizzeria getPizzeria() {
        return this.pizzeria;
    }
    
    private ArrayList<PizzaType> setupMenu() {
        ArrayList<PizzaType> newMenu = new ArrayList<>();
        Ingredient[] allIngs = Ingredient.values();
        
        String countStr = JOptionPane.showInputDialog(null, "How many pizzas do you want in your menu? (1-5)", "Menu Setup", JOptionPane.QUESTION_MESSAGE);
        int count = 1;
        try {
            if (countStr == null) {
                count = 3;
            } else {
                count = Integer.parseInt(countStr);
                if (count < 1) {
                    count = 1;
                } else if (count > 5) {
                    count = 5;
                }
            }
        } catch (NumberFormatException e) { 
            count = 3; 
        }
    
        for (int i = 0; i < count; i++) {
            JPanel panel = new JPanel(new GridLayout(0, 1));
            JTextField nameField = new JTextField("Pizza " + (i + 1));
            
            panel.add(new JLabel("Name for pizza #" + (i + 1) + ":"));
            panel.add(nameField);
            panel.add(new JLabel("Select ingredients (Dough is automatic):"));
    
            JCheckBox[] checkBoxes = new JCheckBox[allIngs.length];
            for (int j = 0; j < allIngs.length; j++) {
                checkBoxes[j] = new JCheckBox(allIngs[j].getName());
                if (allIngs[j] == Ingredient.DOUGH) {
                    checkBoxes[j].setSelected(true);
                    checkBoxes[j].setEnabled(false); 
                }
                panel.add(checkBoxes[j]);
            }
    
            int result = JOptionPane.showConfirmDialog(null, panel, "Create Pizza " + (i + 1) + " of " + count, JOptionPane.OK_CANCEL_OPTION);
    
            if (result == JOptionPane.OK_OPTION) {
                ArrayList<Ingredient> selected = new ArrayList<>();
                for (int j = 0; j < allIngs.length; j++) {
                    if (checkBoxes[j].isSelected()) {
                        selected.add(allIngs[j]);
                    }
                }
                
                String finalName;
                if (nameField.getText().trim().isEmpty()) {
                    finalName = "Custom " + (i + 1);
                } else {
                    finalName = nameField.getText();
                }
                newMenu.add(new PizzaType(finalName, 5.0, selected.toArray(new Ingredient[0])));
            } else {
                newMenu.add(new PizzaType("Standard", 5.0, new Ingredient[]{Ingredient.DOUGH, Ingredient.TOMATO, Ingredient.CHEESE}));
            }
        }
        return newMenu;
    }
    
    private void updateGUI(String message, boolean isError) {
        if (this.pizzeria.getIncome() < 0) {
            this.pizzeriaGUI.showBankruptDialog(this.pizzeria.getIncome());
            System.exit(0); 
            return;
        }

        boolean shopOpen = ((this.currentDay - 1) % SHOP_INTERVAL == 0);
        
        this.pizzeriaGUI.updateDashboard(this.currentDay, this.dayTimeLeft, this.pizzeria.getIncome(), shopOpen, this.eventManager.getCurrentEvent().getFullName());
        this.pizzeriaGUI.updateOrders(this.pizzeria.getActiveOrders());
        this.pizzeriaGUI.updateInventory(this.pizzeria.getInventory());
        
        if (message != null) {
            this.pizzeriaGUI.displayMessage(message, isError);
        }
    }
    
    private void applyRatEffect() {
        boolean somethingEaten = false;
        for (Ingredient ing : Ingredient.values()) {
            if (Math.random() < 0.4) {
                int loss = 1 + (int)(Math.random() * 5); 
                for (int i = 0; i < loss; i++) {
                    this.pizzeria.getInventory().removeOneItem(ing);
                }
                somethingEaten = true;
            }
        }
        
        if (somethingEaten) {
            this.pizzeriaGUI.updateInventory(this.pizzeria.getInventory());
            this.pizzeriaGUI.displayMessage("RATS! They ate some of your supplies!", true);
        }
    } 
}