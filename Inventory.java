/**
 * Sklad pizzerie, spravuje množstvo zásob pomocou poľa.
 */
public class Inventory {
    private int[] amounts; 

    /**
     * Konštruktor pre sklad, ktorý vytvorí list s dĺžkou podľa po'čtu ingrediencií. 
     */
    public Inventory() {
        this.amounts = new int[Ingredient.values().length];
    }

    /**
     * Metóda na pridanie ingrediencie do skladu.
     * @param ing určuje typ ingrediencie
     * @param amount určuje množstvo
     */
    public void addItems(Ingredient ing, int amount) {
        this.amounts[ing.ordinal()] += amount;
    }

    /**
     * odstránenie jednej jednotky určitej ingrediencie
     * @param ing určuje, ktorej ingrediencie ubudne množstvo o 1
     */
    public void removeOneItem(Ingredient ing) {
        int index = ing.ordinal();
        if (this.amounts[index] > 0) {
            this.amounts[index]--;
        }
    }

    /**
     * Vracia množstvo danej ingrediencie podľa jej indexu.
     * @param ing určuje, ktorej ingrediencie chceme index
     * @return množstvo danej ingrediencie ako int
     */
    public int getAmount(Ingredient ing) {
        return this.amounts[ing.ordinal()];
    }

    /**
     * Kontroluje, či je v sklade dostatok surovín pre pole pízz. Ak nie je, vráti meno ingrediencie, ktorej nie je dostatok. 
     * @param pizzas vkladá pole pízz
     * @return null ak máme dostatok surovín, inak názov ingrediencie ktorá chýba
     */
    public String checkAvailability(PizzaType[] pizzas) {
        int[] temporaryStock = this.amounts.clone(); 

        for (PizzaType pizza : pizzas) {
            for (Ingredient ing : pizza.getIngredients()) {
                int index = ing.ordinal();
                if (temporaryStock[index] > 0) {
                    temporaryStock[index]--;
                } else {
                    return ing.getName(); 
                }
            }
        }
        return null;
    }
}