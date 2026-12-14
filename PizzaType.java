/**
 * Trieda reprezentujúca typ pizze, jej recept (t.j. z akých ingrediencií sa skladá a výpočet ceny podľa určitej základnej ceny a cien ingrediencií.
 */
public class PizzaType {
    private final String name;
    private final double basePrice;
    private final Ingredient[] ingredients;
    
    /**
     * Konštruktor pre triedu, vytvorí určitý typ Pizze.
     * @param name určuje meno pizze
     * @param basePrice určuje základnú sadzbu za danú pizzu (bez ceny ingrediencií)
     * @param ingredients obsahuje zoznam ingrediencií na dnaú pizzu
     */
    public PizzaType(String name, double basePrice, Ingredient[] ingredients) {
        this.name = name;
        this.basePrice = basePrice;
        this.ingredients = ingredients;
    }

    /**
     * Vypočíta predajnú cenu pizze na základe ceny ingrediencií (dvojnásobok ceny každej ingrediencie) a jej základnej ceny. 
     * @return vypočítaná cena ako double
     */
    public double calculatePrice() {
        double total = this.basePrice;
        for (Ingredient ing : this.ingredients) {
            total += (ing.getPrice() * 2.0); 
        }
        return Math.round(total * 10.0) / 10.0;
    }

    /**
     * Vráti zoznam ingrediencií ako jeden reťazec.
     * @return String s vypísanými všetkými ingredienciami cez čiarku
     */
    public String getIngredientsText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < this.ingredients.length; i++) {
            sb.append(this.ingredients[i].getName());
            if (i < this.ingredients.length - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }
    
    /**
     * Vráti názov pizze.
     * @return názov pizze ako String
     */
    public String getName() { 
        return this.name; 
    }
    
    /**
     * Vráti zoznam ingrediencií danej pizze.
     * @return list ingrediencií ako jednorozmerné pole
     */
    public Ingredient[] getIngredients() { 
        return this.ingredients; 
    }
}