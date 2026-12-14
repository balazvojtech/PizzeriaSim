/* 
 * Pri vypracovávaní tejto triedy som na začiatok použil tento tutoriál: https://youtu.be/o5GOEDT-3hg?si=gwnBk9njuu9iy7wj
 * Neskôr som išiel podľa trochu podrobnejšieho: https://youtu.be/Kmgo00avvEw?si=77fvDzoUW1avQBWL
 *
 * Trieda je dlhšia, ale keďže všetko spadá pod GUI tak som ju nechal takúto dlhú. Jediná oddelená časť je trieda shop, ktorá spravuje GUI obchodu.
 */

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.awt.Color;
import java.awt.Font;

import java.util.ArrayList;

/**
 * Riadi hlavné grafické rozhranie celej hry. Obsahuje hlavné okno, ktoré je rozdelené na 4 hlavné časti, z ktorých sa niektoré ešte delia na podčasti. 
 * Hore sa nachádza prehľad s počtom dní, aktuálnym stavom peňazí a časom. 
 * V strede obrazovky patrí najväčšia plocha samotných objednávkam. 
 * Vpravo sa nachádza panel s informáciami o aktuálnych zásobách v sklade, menu - pizze a jednotlivé ingrediencie + cena a pod nimi 3 tlačidlá - 
 * - na nákup bonusového času, na otvorenie obchodu a na ukončenie dňa. 
 * Dole sa nachádza malá plocha pre "správy" od hry. 
 */
public class PizzeriaGUI {

    private JFrame frame;
    private JPanel ordersContainer;
    private JTable inventoryTable;
    private JLabel dayTimeLabel;
    private JLabel incomeLabel;
    private JLabel shopStatusLabel;
    private JLabel messageLabel;
    private JButton shopButton;
    private JButton endDayButton;
    private JLabel eventLabel;

    private Game game;
    private Shop shop;

    /**
     * Konštruktor na GUI, ktorý si berie inštanciu hry, aktivuje okno a zobrazí menšie okno s pravidlami. Zároveň si vytvorí obchod. 
     */
    public PizzeriaGUI(Game game) {
        this.game = game;
        this.initializeFrame();
        this.shop = new Shop(game, this.frame);
        this.showRulesDialog();
    }
    
    /**
     * Aktualizuje údaje v hornej informačnej lište - deň, čas, peniaze a status obchodu (otvorený/zatvorený).
     * @param day aktualizuje aktuálny deň
     * @param time aktualizuje zostávajúci čas
     * @param income aktualizuje financie
     * @param shopOpen aktualizuje zobrazenie, či je obchod otvorený alebo nie
     * @param eventText obsahuje názov + popis aktuálneho eventu
     */
    public void updateDashboard(int day, int time, double income, boolean shopOpen, String eventText) {
        this.dayTimeLabel.setText("DAY: " + day + " | TIME: " + time + " min");
        this.incomeLabel.setText(String.format("CASH: %.1f€", income));
        if (shopOpen) {
            this.shopStatusLabel.setText("SHOP: **OPEN**");
            this.shopStatusLabel.setForeground(new Color(0, 150, 0));
        } else {
            this.shopStatusLabel.setText("SHOP: CLOSED");
            this.shopStatusLabel.setForeground(Color.RED);
        }
        this.eventLabel.setText("EVENT: " + eventText);
    }
    
    /**
     * Aktualizuje zoznam objednávok v GUI.
     */
    public void updateOrders(ArrayList<Order> orders) {
        this.ordersContainer.removeAll();
        GameEvent currentEvent = this.game.getEventManager().getCurrentEvent();
    
        for (int i = 0; i < orders.size(); i++) {
            final int index = i;
            Order o = orders.get(i);
            
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
            row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
    
            JLabel statusLabel = new JLabel(o.getStatusText());
            statusLabel.setForeground(o.getStatusColor());
            statusLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
            
            JLabel details = new JLabel(o.getFullDetailsText());
            details.setPreferredSize(new Dimension(350, 20));
            details.setToolTipText(o.getPizzaSummary());
    
            JLabel priceLabel = new JLabel(String.format("%.1f €", o.getFinalPrice(currentEvent)));
            priceLabel.setForeground(o.getPriceColor(currentEvent));
            if (currentEvent == GameEvent.VIP_GUEST) {
                priceLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
            }
    
            JLabel timeLabel = new JLabel(o.getFinalPrepTime(currentEvent) + " min");
            timeLabel.setForeground(o.getTimeColor(currentEvent));
    
            JButton btn = new JButton("Fulfill");
            btn.setFocusable(false);
            btn.addActionListener(e -> this.game.handleFulfillOrder(index));
    
            row.add(statusLabel);
            row.add(details);
            row.add(priceLabel);
            row.add(timeLabel);
            row.add(btn);
            
            this.ordersContainer.add(row);
        }
    
        this.ordersContainer.revalidate();
        this.ordersContainer.repaint();
    }
    
    /**
     * Aktualizuje stav inventára/skladu + vypisuje aktuálne hodnoty do "tabuľky". Po každej akcii znova načíta aktuálne údaje a prepíše tabuľku.
     * @param inventory berie aktuálny stav skladu
     */
    public void updateInventory(Inventory inventory) {
        Ingredient[] allIngs = Ingredient.values();
        Object[][] data = new Object[allIngs.length][3]; 
        
        for (int i = 0; i < allIngs.length; i++) {
            Ingredient ing = allIngs[i];
            data[i][0] = ing.getName();
            data[i][1] = ing.getPrice();
            data[i][2] = inventory.getAmount(ing);
        }
        
        String[] columnNames = {"Ingredient", "Price (€)", "Quantity"};
        this.inventoryTable.setModel(new javax.swing.table.DefaultTableModel(data, columnNames));
    }
    
    /**
     * Metóda na zobrazenie správy.
     * @param message predstavuje správu, ktorú chceme vypísať
     * @param isError určuje vizuálny štýl - ak je True -> červená, inak tmavozelená.
     */
    public void displayMessage(String message, boolean isError) {
        this.messageLabel.setText(message);
        if (isError) {
            this.messageLabel.setForeground(Color.RED);
        } else {
            this.messageLabel.setForeground(new Color(0, 100, 0));
        }
    }
    
    /**
     * Okno po spustení hry a vytvorení menu s pravidlami hry.
     */
    public void showRulesDialog() {
        String rules = "Welcome in Pizzeria Simulator!\n\n"
                     + "RULES:\n"
                     + "1. Goal: Earn the most in 10 days and dont go bankrupt.\n"
                     + "2. Everyday you have 420 minutes. Preparation time for 1 pizza is 30 minutes.\n"
                     + "3. Shop is open every 3 days.\n"
                     + "4. Unfinished orders move to the next day. If they are late, you are PENALISED!";
                     
        JOptionPane.showMessageDialog(this.frame, rules, "Pizzeria Simulator: Rules", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Okno, ktoré sa zobrazí vždy na konci dňa s aktuálnym stavom financií. 
     * @param income predstavuje aktuálny stav peňazí
     */
    public void showEndDayDialog(double income) {
        JOptionPane.showMessageDialog(this.frame, "The day ended. Current cash: " + income + "€", "End of the day", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Okno so správou o bankrote. 
     * @param income berie aktuálny stav peňazí aj v zápornej forme, aby poukázal na výšku bankrotu.
     */
    public void showBankruptDialog(double income) {
        JOptionPane.showMessageDialog(this.frame, "Your financial state: " + income + "€. !!! BANKROT !!!", "END OF THE GAME", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Okno s obchodom ingrediencií. 
     * @param currentIncome obsahuje aktuálny stav peňazí
     * @param inventory berie aktuálny stav ingrediencií v sklade
     * @param allIngs berie zoznam všetkých ingrediencií
     */
    public void showShopDialog(double currentIncome, Inventory inventory, Ingredient[] allIngs) {
        this.shop.showShopDialog(currentIncome, inventory, allIngs);
    }
    
    private void initializeFrame() {
        this.frame = new JFrame("Pizzeria Simulator (GUI)");
        this.frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.frame.setSize(1200, 900);
        this.frame.setLocationRelativeTo(null); 

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mainPanel.add(this.createDashboardPanel(), BorderLayout.NORTH);
        mainPanel.add(this.createOrderPanel(), BorderLayout.CENTER);
        mainPanel.add(this.createSidePanel(), BorderLayout.EAST);
        mainPanel.add(this.createMessageBar(), BorderLayout.SOUTH);

        this.frame.add(mainPanel);
        this.frame.setVisible(true);
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panel.setBorder(BorderFactory.createTitledBorder("state of Pizzeria"));
        
        this.dayTimeLabel = new JLabel("DAY: - | TIME: -");
        this.incomeLabel = new JLabel("CASH: -€");
        this.shopStatusLabel = new JLabel("SHOP: -");
        
        this.dayTimeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        this.incomeLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        
        this.eventLabel = new JLabel("EVENT: -");
        this.eventLabel.setForeground(new Color(0, 50, 200)); 
        
        panel.add(this.dayTimeLabel);
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(this.incomeLabel);
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(this.shopStatusLabel);
        panel.add(new JSeparator(SwingConstants.VERTICAL));
        panel.add(this.eventLabel);
        return panel;
    }

    private JPanel createOrderPanel() {
        this.ordersContainer = new JPanel();
        this.ordersContainer.setLayout(new BoxLayout(this.ordersContainer, BoxLayout.Y_AXIS));
        
        JScrollPane scrollPane = new JScrollPane(this.ordersContainer);
        scrollPane.setBorder(BorderFactory.createTitledBorder("OPEN ORDERS"));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createSidePanel() {
        JPanel sidePanel = new JPanel(new BorderLayout());
        sidePanel.add(this.createInventoryPanel(), BorderLayout.NORTH);
        sidePanel.add(this.createActionPanel(), BorderLayout.CENTER);
        return sidePanel;
    }

    private JPanel createInventoryPanel() {
        String[] columnNames = {"Ingredient", "Price (€)", "Quantity"};
        Object[][] data = new Object[Ingredient.values().length][3]; 
        
        this.inventoryTable = new JTable(data, columnNames);
        this.inventoryTable.setFont(new Font("SansSerif", Font.ITALIC, 13));
        this.inventoryTable.setEnabled(false); 
        
        JScrollPane scrollPane = new JScrollPane(this.inventoryTable);
        scrollPane.setPreferredSize(new Dimension(400, 250)); 
        scrollPane.setBorder(BorderFactory.createTitledBorder("STORAGE"));

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JTextArea menuArea = new JTextArea();
        menuArea.setEditable(false);
        menuArea.setLineWrap(true);
        menuArea.setWrapStyleWord(true);
        menuArea.setFont(new Font("SansSerif", Font.ITALIC, 13));
        menuArea.append("MENU:\n");
        for (PizzaType p : this.game.getPizzeria().getMenu()) {
            menuArea.append(p.getName() + " (" + p.calculatePrice() + "€, " + p.getIngredientsText() +  ")\n");
        }
        menuArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        panel.add(menuArea, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("ACTIONS"));
    
        this.shopButton = new JButton("ENTER SHOP");
        this.shopButton.addActionListener(e -> this.game.handleShopEntry());
        
        this.endDayButton = new JButton("FINISH DAY");
        this.endDayButton.addActionListener(e -> this.game.handleEndDay());
        
        JButton buyTimeButton = new JButton("Buy Overtime (+60m)");
        buyTimeButton.addActionListener(e -> this.game.handleBuyTime());
    
        panel.add(this.shopButton);
        panel.add(this.endDayButton);
        panel.add(buyTimeButton);
        
        return panel;
    }

    private JPanel createMessageBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        this.messageLabel = new JLabel("Ready to start the day.");
        panel.add(this.messageLabel);
        panel.setBorder(BorderFactory.createTitledBorder("Messages from Pizzeria"));
        
        return panel;
    } 
    
    private int getQuantity(JTextField field) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (Exception e) {
            return 0;
        }
    }
}