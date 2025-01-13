# BONUS | Gestionarea traseelor si evitarea interferentelor intre avioane

## Descriere

Pentru a gestiona traseele avioanelor si a evita interferentele, fiecare avion va avea un traseu planificat, compus din checkpoint-uri si ore asociate. Prin intermediul unei metode in clasa `FlightsManager`, se vor verifica suprapunerile intre traseele avioanelor, asigurand alocarea unui traseu sigur pentru fiecare zbor. In caz de conflicte, se va refuza alocarea avionului prin aruncarea unei exceptii, cum ar fi `UnavailableRoute` sau se va sugera un alt traseu pentru zbor (mai complicat de implementat, deci o sa merg pe varianta de aruncare a unei exceptii).

### Integrarea in proiect

Pentru a integra aceasta functionalitate in proiect, sunt necesare urmatoarele modificari:

#### Clase noi

* **`FlightRoute`**: traseul unui avion
  * **Atribute**:
    * `checkpoints`: `LinkedHashMap<String, LocalDateTime>` - o colectie care mapeaza denumirea checkpoint-ului (cheie de tip `String`) la ora asociata (valoare de tip `LocalDateTime`) pentru fiecare checkpoint, mentinand ordinea de inserare
  * **Metode**:
    * `addCheckpoint(String checkpoint, LocalDateTime time)`: adauga un checkpoint la traseu
    * `interferesWith(FlightRoute otherRoute)`: verifica daca traseul curent interfereaza cu alt traseu

* **`Checkpoint`**: un punct de control pe traseu
  * **Atribute**:
    * `String name` - denumirea checkpoint-ului
    * `Coordinates coordinates` - coordonatele geografice ale punctului
    * `LocalTime time` - ora asociata trecerii prin checkpoint

* **`Coordinates`**: coordonatele geografice (latitudine si longitudine)
  * **Atribute**:
    * `double latitude` - latitudinea
    * `double longitude` - longitudinea

#### Modificari la clasele existente

* **`Airplane`**:
  * **Atribute**:
    * `FligntRoute flightRoute` - obiect care reprezinta traseul asociat avionului
  * **Metode**:
    * `setFlightRoute(FlightRoute route)`- seteaza traseul avionului
    * `getFlightRoute()`- returneaza traseul asociat avionului

* **`FlightsManager`**:
  * **Atribute**:
    * `ArrayList<FlightRoute> activeRoutes` - lista de obiecte `FlightRoute` care reprezinta traseele active
  * **Metode**:
    * `addRoute(FlightRoute newRoute)`: verifica daca un traseu nou interfereaza cu altele. Daca nu exista conflicte, adauga traseul la lista de trasee active. Daca gaseste conflicte, arunca o exceptie de tip `UnavailableRoute`.

**Exemplu de input**:

10:00:00 - allocate_plane - wide body - Airbus A380 - LX2208 - Bucharest - Paris - 00:30:00 - Alpha

10:05:00 - add_checkpoint - LX2208 - Craiova - 44.3186, 23.8000 - 10:30:00

10:10:00 - add_checkpoint - LX2208 - Timisoara - 45.7555, 21.2375 - 11:00:00

10:15:00 - allocate_plane - narrow body - Airbus A320 - W43047 - Bucharest - Vienna - 00:30:00 - Bravo

10:20:00 - add_checkpoint - W43047 - Craiova - 44.3186, 23.8000 - 10:30:00

10:25:00 - add_checkpoint - W43047 - Arad - 46.1866, 21.3123 - 11:15:00

**Output**:

`Route conflict detected for flight: W43047 at checkpoint Craiova - 10:30:00`

Zborul LX2208 are un traseu care include checkpoint-ul Craiova la ora 10:30:00 => alocarea avionului W43047 este refuzata, deoarece traseul sau interfereaza cu cel al avionului LX2208 la acelasi checkpoint si ora.
