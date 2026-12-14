# Dokumentácia, Pizzeria Simulator

Kód je v angličtine lebo si myslím že je tak prehľadnejší a čítateľnejší, zatiaľ čo dokumentácia a dokumentačné komentáre sú v slovenčine.

## 1. Používateľská príručka

Pizzeria Simulator je simulačná hra, ktorá simuluje objednávky v Pizzérii. Cieľom hráča je úspešne viesť pizzeriu 10 dní, spravovať suroviny, vybavovať objednávky a udržať pizzériu v zisku aj počas rôznych eventov.

Hra sa spúšťa cez hlavnú triedu `Main`. Po spustení sa zobrazí okno, kde si hráč môže zadefinovať vlastné menu (koľko chce pízz, názvy pízz a ingrediencie z ktorých sa skladajú). Následne sa otvorí hlavné herné okno. Hlavné okno je rozdelené do niekoľkých sekcií:

* **Dashboard, Horný panel:** Zobrazuje aktuálny deň, zostávajúci čas v minútach, stav financií a aktuálny "event" (udalosť dňa).
* **Objednávky:** Zoznam aktuálnych objednávok od zákazníkov. Každá objednávka obsahuje meno zákazníka, typy pízz, čas potrebný na uskutočnenie, zisk a tlačidlo na jej vybavenie.
* **Inventory:** Prehľad aktuálnych zásob surovín (cesto, paradajky, syr, šunka, atď.). Pod touto tabuľkou sa nachádza aj aktuálne Menu Pizzerie, kde je zoznam pízz, jej cena a ingrediencie ku každej.

### Akcie
* **Enter Shop:** Umožňuje nákup surovín (obchod sa otvára každé 3 dni)
* **Finish Day:** Ukončí aktuálny deň, vyhodnotí objednávky ktoré čakajú, odčíta prípadné objednávky ktoré čakali moc dlho a generuje nové na ďalší deň.
* **Buy Overtime:** Umožňuje dokúpiť si čas (60 minút za 60 eur)

Každý deň sa náhodne vyberá udalosť. Môže ísť o pozitívne udalosti (VIP hosť, zľavy u dodávateľa) alebo negatívne (potkany, výpadok prúdu, zdraženie paradajok...). Hra končí po 10 dňoch. Ak zostatok na účte klesne do mínusu (bankrot), hra končí okamžite.

---

## 2. Programátorská príručka

* **`Main`** – Vstupný bod celej aplikácie. Obsahuje metódu `main`, ktorá inicializuje hru a spúšťa úvodné nastavenia pizzerie.
* **`Game`** – Hlavný kontrolér a manažér hry. Spravuje hernú slučku, striedanie dní, odpočítavanie času a prepája fungovanie pizzerie s grafickým rozhraním. Rieši aj nákup extra času a aplikuje dopady eventov na hru.
* **`EventManager` a `GameEvent`** – Zabezpečujú systém náhodných udalostí. `GameEvent` je enum s definíciami udalostí a ich vplyvov. `EventManager` využíva algoritmus váženého náhodného výberu, vďaka čomu majú niektoré udalosti (napr. bežný deň) vyššiu pravdepodobnosť než iné.
* **`Pizzeria`** – Rieši ekonomiku a prevádzku. Spravuje financie, sklad a zoznam aktívnych objednávok (využíva `ArrayList`). Obsahuje dôležitú logiku pre „nočné upratovanie“, kde sa po skončení dňa vyhodnocujú nevybavené objednávky a udeľujú prípadné pokuty.
* **`Inventory`** – Reprezentuje skladové zásoby. Dáta sú uložené v poli, kde indexy priamo zodpovedajú ingredienciám z enumu. Jedna z hlavných metód je metóda `checkAvailability`, ktorá cez klonovanie objektu overuje, či je v sklade dosť surovín na celú objednávku predtým, než sa reálne odčítajú.
* **`PizzaType` a `Order`** – `PizzaType` definuje zloženie pizze a jej základnú cenu. `Order` reprezentuje konkrétnu objednávku od zákazníka. Táto trieda si dynamicky prepočítava finálnu cenu a zisk podľa toho, či je práve aktívny nejaký cenový bonus (napr. VIP hosť).
* **`PizzeriaGUI`** – Hlavné grafické rozhranie postavené na knižnici `javax.swing`. Zobrazuje všetky dôležité informácie (dashboard, sklad, menu) a spracováva interakcie od používateľa cez listenery.
* **`Shop`** – Samostatné okno pre nákup surovín. Rieši logiku nákupného košíka a prepočítava celkovú sumu pred potvrdením. Oddelil som ho od hlavného GUI, aby bol kód prehľadnejší a ľahšie sa v ňom orientovalo.

Z programátorského hľadiska je celá hra postavená tak, aby som oddelil logiku od samotného grafického rozhrania. Hlavnou triedou je trieda `Game`, ktorá funguje ako taký manažér – riadi striedanie dní, odpočítava čas a v podstate hovorí ostatným triedam, čo majú robiť. Jadro hry stojí na konkrétnych objektoch, kde som sa snažil o rozumné zapuzdrenie dát, aby každá trieda riešila len to, čo má. Napríklad trieda `Pizzeria` sa stará o peniaze a zoznam objednávok (používam tu `ArrayList`, aby som mohol s objednávkami dynamicky pracovať), zatiaľ čo `Inventory` rieši skladové zásoby pomocou polí, kde indexy zodpovedajú jednotlivým ingredienciám z enumu.

Pri programovaní som si musel dávať pozor hlavne na prácu s dátami a referenciami. Preto napríklad pri kontrole dostupnosti surovín v sklade používam metódu `.clone()`. Vytvorím si totiž dočasnú kópiu skladu, na ktorej si overím, či viem pripraviť celú objednávku naraz (všetky pizze v nej), a až keď je to potvrdené, reálne odčítam suroviny z ostrého skladu. Tým predchádzam tomu, aby mi v polke spracovania objednávky došlo cesto a hra zostala v nejakom medzistave.

Snažil som sa hru aj nejako obzvlášniť, aby sa nedialo zakaždým to isté. Použil som na to `EventManager`, ktorý cez algoritmus váženého výberu určuje, aký event sa v daný deň stane. Nie je to teda úplná náhoda, ale niektoré udalosti majú vyššiu šancu na vybratie než iné. Toto mi umožnilo jednoducho ovplyvňovať ekonomiku hry – napríklad pri zdražení paradajok sa len v systéme upraví ich nákupná cena a hneď to má vplyv na zisk hráča.

Hra takisto ošetruje vstupy od používateľa, hlavne pri nastavovaní menu a cien. Aby program nespadol, keď niekto namiesto čísla zadá písmená, použil som `try-catch` bloky, ktoré tieto chyby odchytia a upozornia hráča. Celý kód som písal tak, aby sa dal jednoducho rozšíriť. Ak by som chcel do hry pridať nové ingrediencie alebo nové typy eventov, stačí ich dopísať do príslušného enumu a zvyšok systému ich automaticky spracuje bez toho, aby som musel prepisovať logiku v desiatich iných súboroch (jediné čo by trebalo doplniť pri eventoch sú napr. nejaké špeciálne mechaniky, iná farba textu a tak ďalej).
