import java.util.Random;
import java.util.ArrayList;

/**
 * Trieda, ktorá vyberá event na základe váh jednotlivých eventov.
 */
public class EventManager {
    private GameEvent currentEvent = GameEvent.NORMAL;
    private Random random = new Random();

    /**
     * Vyberie náhodný event. Každý event pridá do zoznamu toľkokrát, akú má váhu a následne z nich náhodne jeden vytiahne.
     */
    public void generateEvent() {
        ArrayList<GameEvent> eventList = new ArrayList<>();
        for (GameEvent e : GameEvent.values()) {
            for (int i = 0; i < e.getWeight(); i++) {
                eventList.add(e);
            }
        }
        int index = this.random.nextInt(eventList.size());
        this.currentEvent = eventList.get(index);
    }

    /**
     * Vracia zvolený event. 
     * @return zvolený event
     */
    public GameEvent getCurrentEvent() {
        return this.currentEvent;
    }
}