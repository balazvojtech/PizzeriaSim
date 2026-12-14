/**
 * Reprezentuje zákazníka s automaticky generovaným menom vo formáte "Customer" + poradové číslo.
 */
public class Customer {
    private static int counter = 1; 
    private String name;

    /**
     * Konštruktor pre zákazníka, kde vytvára aj to automatické číslovanie zákazníkov.
     */
    public Customer() {
        this.name = "Customer " + counter++;
    }

    /**
     * Vráti meno zákazníka.
     * @return meno zákazníka ako String
     */
    public String getName() {
        return this.name;
    }
}