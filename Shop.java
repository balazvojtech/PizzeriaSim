/* 
 * Rovnako ako pri triede PizzeriaGUI som využil tieto tutoriály hlavne pri metóde showShopDialog. 
 * https://youtu.be/o5GOEDT-3hg?si=gwnBk9njuu9iy7wj
 * https://youtu.be/Kmgo00avvEw?si=77fvDzoUW1avQBWL
 */

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JOptionPane;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * Trieda Shop má na starosti celé GUI obchodu -> vykreslenie hlavného okna, tlačidlo na prepočítanie ceny a potvrdzovacie okno. 
 */
public class Shop {
    private final Game game;
    private final JFrame parentFrame;

    /**
     * Konštruktor pre obchod. Zoberie si inštanciu hry a hlavné okno celej hry, aby sa vedelo správne zobraziť.
     * @param game reprezentuje hru
     * @param parentFrame reprezentuje hlavné herné okno
     */
    public Shop(Game game, JFrame parentFrame) {
        this.game = game;
        this.parentFrame = parentFrame;
    }

    /**
     * Zabezpečuje vykreslenie obchodu v okne. 
     * @param currentIncome berie aktuálny stav financií
     * @param inventory berie sklad
     * @param allIngs berie zoznam všetkých ingrediencií
     */
    public void showShopDialog(double currentIncome, Inventory inventory, Ingredient[] allIngs) {
        double multiplier = this.game.getEventManager().getCurrentEvent().getPriceMultiplier();
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        JPanel gridPanel = new JPanel(new GridLayout(0, 1, 2, 2));
        JTextField[] quantityFields = new JTextField[allIngs.length];
        int percent = (int)Math.round(Math.abs((multiplier - 1.0) * 100));

        if (multiplier != 1.0) {
            String trend;
            Color trendColor;
        
            if (multiplier > 1.0) {
                trend = "UP (+";
                trendColor = Color.RED;
            } else {
                trend = "DOWN (-";
                trendColor = new Color(0, 150, 0);
            }
            
            JLabel priceWarning = new JLabel(" MARKET TREND: Prices are " + trend + percent + "%) ");
            priceWarning.setFont(new Font("SansSerif", Font.BOLD, 12));
            priceWarning.setForeground(trendColor);
            
            mainPanel.add(priceWarning, BorderLayout.NORTH);
        } else {
            mainPanel.add(new JLabel("Available Money: " + currentIncome + "€"), BorderLayout.NORTH);
        }

        for (int i = 0; i < allIngs.length; i++) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
            double adjPrice = Math.round((allIngs[i].getPrice() * multiplier) * 10.0) / 10.0;
            String info = String.format("%d. %-10s (%.1f€) [In Stock: %d]", i + 1, allIngs[i].getName(), adjPrice, inventory.getAmount(allIngs[i]));
            quantityFields[i] = new JTextField("0", 3);
            row.add(new JLabel(info));
            row.add(new JLabel(" Buy:"));
            row.add(quantityFields[i]);
            gridPanel.add(row);
        }

        JLabel totalLabel = new JLabel("Total price: 0.0 €");
        JButton calcButton = new JButton("Calculate");
        calcButton.addActionListener(e -> {
            double total = this.calculateTotal(quantityFields, allIngs, multiplier);
            totalLabel.setText(String.format("Total price: %.1f €", total));
            if (total > currentIncome || total < 0) {
                totalLabel.setForeground(Color.RED);
            } else {
                totalLabel.setForeground(new Color(0, 100, 0));
            }
        });

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(totalLabel, BorderLayout.WEST);
        southPanel.add(calcButton, BorderLayout.EAST);
        mainPanel.add(new JScrollPane(gridPanel), BorderLayout.CENTER);
        mainPanel.add(southPanel, BorderLayout.SOUTH);

        if (JOptionPane.showConfirmDialog(this.parentFrame, mainPanel, "LOCAL SHOP", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            this.processPurchase(quantityFields, allIngs, multiplier, currentIncome);
        }
    }

    private double calculateTotal(JTextField[] fields, Ingredient[] ings, double mult) {
        double total = 0;
        for (int i = 0; i < ings.length; i++) {
            total += this.getQuantity(fields[i]) * (ings[i].getPrice() * mult);
        }
        return Math.round(total * 10.0) / 10.0;
    }

    private void processPurchase(JTextField[] fields, Ingredient[] ings, double multiplicator, double income) {
        double total = this.calculateTotal(fields, ings, multiplicator);
        if (total > income) {
            JOptionPane.showMessageDialog(this.parentFrame, "Not enough money!");
        } else {
            for (int i = 0; i < ings.length; i++) {
                int qty = this.getQuantity(fields[i]);
                if (qty > 0) {
                    this.game.executePurchase(ings[i], qty, (i == 0) ? total : 0);
                }
            }
            JOptionPane.showMessageDialog(this.parentFrame, "Purchase successful!");
        }
    }

    private int getQuantity(JTextField field) {
        try { 
            return Integer.parseInt(field.getText().trim()); 
        } catch (Exception e) { 
            return 0; 
        }
    }
}