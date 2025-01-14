[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/tCLXqlpe)
# Tema 2 POO | Air Traffic Control System

## Idee generala
Aplicatia modeleaza un sistem de Air Traffic Control pentru un aeroport din Bucuresti. Acesta primeste comenzi de la un operaotr uman care comunica cu avioanele ce vin sau pleaca. Operatorul utilizeaza un set predefinit de comenzi care permit gestionarea pistelor si avioanelor, scopul principal fiind de a asigura eficienta, corectitudinea si siguranta proceselor de decolare/aterizare.

Pentru elaborarea proiectului am utilizat conceptele esentiale ale OOP (encapsulare, abstractizare, mostenire, polimorfism), precum si exceptii (pentru gestionarea comenzilor eronate si pentru lucrul cu fisierele), colectii eficiente (HashMap si PriorityQueue), genericitate si gestionarea fisierelor I/O. 

## Structura programului
Am structurat proiectul astfel incat sa fie cat mai simplu si intuitiv, pastrand responsabilitatile fiecarei clase bine definite si evitand supraaglomerarea. Pe langa clasele mentionate in enunt, am introdus urmatoarele imbunatatiri pentru o organizare mai clara si eficienta:

* Enum-ul `RunwayStatus`: Acesta reprezinta statusul unei piste ('FREE' sau 'OCCUPIED') intr-un mod intuitiv, similar cu `AirplaneStatus`.
* Clasa `FlightsManager`: Contine implementarea functiilor legate de comenzi, pentru a reduce complexitatea clasei Main.

## _Clase:_

## Airplane
Clasa abstracta care modeleaza caracteristicile unui avion.

 #### <ins> Atribute </ins>

* private `String model`;               - modelul avionului
* private `String flightId`;            - id-ul zborului
* private `String departureLocation`;   - locatia de plecare
* private `String arrivalLocation`;     - destinatia
* private `LocalTime desiredTime`;      - timpul dorit de decolare/aterizare
* private `LocalTime actualTime`;       - timpul real la care a decolat/aterizat (se actualizeaza cand se da comanda permission_for_maneuver)
* private `AirplaneStatus status`;      - statusul (WAITING_FOR_TAKEOFF, DEPARTED, WAITING_FOR_LANDING, LANDED)
* private `boolean hasEmergency`;       - marcheaza daca avionul are o urgenta (are prioritate la aterizare)


#### <ins> Metode </ins> 
* `public String toString()` - afiseaza informatiile despre avion, in formatul cerut: `<model> - <id> - <plecare> - <destinatie> - <status> - <timpul dorit> - <dacă se aplica: timpul concret>`


## WideBodyAirplane si NarrowBodyAirplane
Cele doua clase sunt derivate din clasa Airplane si reprezinta cele doua tipuri de avioane care pot decola/ateriza pe o pista, in functie de dimensiunile lor.

#### <ins>  Atribute </ins> 
* mostenesc atributele clasei parinte

#### <ins> Metode </ins>
* `public String toString()` - suprascrie metoda `toString` din clasa parinte, adaugand la inceputul descrierii "Wide Body - ", respectiv "Narrow Body - "


## Runway
Gestioneaza o pista de aterizare sau decolare si este modelata prin genericitate (`Runway<T extends Airplane>`), pentru a accepta doar obiecte de tip `Airplane`: fie `WideBodyAirplane`, fie `NarrowBodyAirplane`.

#### <ins> Atribute </ins>
* private `String id`;                    - id-ul pistei
* private `String usage`;                 - pentru ce este folosita pista ("landing" sau "takeoff")
* private `LocalTime availableAt`;        - timpul la care pista devine utilizabila
* private `RunwayStatus status`;          - statusul pistei ('FREE' sau 'OCCUPIED')
* private `PriorityQueue<T> airplanes`;   - coada de prioritati cu toate avioanele ce apartin pistei (gestioneaza eficient avioanele in functie de omparatorii definiti)

#### <ins> Metode </ins>
* `public boolean isAvailable(LocalTime timestamp)` - verifica daca pista  e utilizabila la momentul de timp dat ca parametru (`timestamp`)
* `public void addAirplane(T airplane) throws IncorrectRunwayException` - adauga avionul in coelctia de avioane a pistei
    * arunca exceptia `IncorrectRunwayException` daca avionul dat ca parametru nu respecta tipul pistei (landing sau takeoff), adica daca pista este de decolare, iar avionul vrea sa aterizeze sau invers

* `public Airplane getAirplane(LocalTime timestamp) throws UnavailableRunwayException` - returneaza avionul cu prioritatea cea mai mare din colectia de avioane
    * arunca exceptia `UnavailableRunwayException` daca se incearca extragerea din coada atunci cand pista nu e utilizabila (foloseste functia `isAvailable(LocalTime timestamp)` pentru a verifica)

* `public String getDescription()` - returneaza descriere pistei asa cum e necesar pentru comanda runway_info: `<id> - <status>`, urmat apoi pe cate o linie de descrierea avioanelor programate pe aceasta pista, in ordinea prioritatii lor.
    * foloseste o copie a cozii de avioane pentru a extrage corect fiecare avion in functie de prioritate.

* `public String toString()` - returneaza descriere pistei asa cum se cere in enunt: `<id>`, urmat apoi pe cate o linie de descrierea avioanelor programate pe aceasta pista, in ordinea prioritatii lor.
    * foloseste o copie a cozii de avioane pentru a extrage corect fiecare avion in functie de prioritate.

#### <ins> Comparatori </ins>
* private `Comparator<T> takeoffComparator()` - comparatorul pentru avioanele care decoleaza
    * prioritatea se face crescator in functie de timpul dorit de decolare al avioanelor
* private `Comparator<T> landingComparator()` - comparatorul pentru avioanele care aterizeaza
    * prioritatea se face in primul rand daca avionul este marcat ca avand o urgenta, si apoi in functie de timpul dorit de aterizare

## FlightsManager
Contine implementarile pentru functiile legate de comenzi. Este practic o clasa auxiliara, folosita pentru a separa clar responsabilitatile in proiect si pentru a nu aglomara clasa Main. Voi folosi metodele din clasa aceasta in metoda main() pentru a executa comenzile date de operator.

#### <ins> Atribute </ins>
Folosesc HashMap ca sa fie cat mai eficienta cautarea unei piste sau a unui avion. Folosesc 2 HasMap-uri diferite pentru pistele ce accepta avioane wide, respectiv pentru cele narrow, pentru a evita warning-urile la cast-uri.

* `private final HashMap<String, Runway<WideBodyAirplane>> wideRunways` - HashMap pentru pistele wide din aeroport (cheia este id-ul pistei)
* `private final HashMap<String, Runway<NarrowBodyAirplane>> narrowRunways` - HashMap pentru pistele narrow din aeroport (cheia este id-ul pistei)
* `private final HashMap<String, Airplane> airplanes` - HashMap pentru toate avioanele din aeroport (cheia este id-ul zborului)

#### <ins> Metode </ins>
* `public void addRunwayInUse(String[] parts)` - creeaza o pista si o adauga in HashMap-ul corespunzator, in functie de tipul de avion acceptat ('wide body' sau 'narrow body')
* `public void allocatePlane(String[] parts) throws IncorrectRunwayException` - creeaza un avion si il aloca unei piste specifice       
    * verifica tipul avionului ('wide body' sau 'narrow body'), cauta pista dupa id in HashMap-ul corespunzator, apoi foloseste functia `allocatePlaneGeneric` pentru a adauga avionul creat in colectia pistei gasite
    * arunca exceptia `IncorrectRunwayException` daca pista nu este compatibila cu tipul avionului ('landing' sau 'takeoff')
* `public <T extends Airplane> void allocatePlaneGeneric(Runway<T> runway, T airplane) throws IncorrectRunwayException` - metoda generica pentru alocarea unui avion de tip `T` unei piste (o folosesc pentru a elimina duplicarea codului in metoda `allocatePlane`)
    * verifica compatibilitatea tipului de avion cu pista ('landing' sau 'takeoff'), intrucat foloseste metoda `addAirplane` din clasa Runway pentru a adauga avionul in coada de prioritati a pistei
    * arunca exceptia `IncorrectRunwayException` daca pista nu este compatibila cu tipul avionului
* `public String getFlightInfo(String[] parts)` - returneaza descrierea zborului cu id-ul dat (foloseste metoda `toString` din una din clasele `WideBodyAirplane` sau `NarrowBodyAirplane`)
* `public String getRunwayInfo(String[] parts) throws IOException` - returneaza descrierea pistei cu id-ul dat (foloseste metoda `getDescription` din clasa Runway)
* `public void permissionForManeuver(String[] parts) throws UnavailableRunwayException` - extrage primul avion ca prioritate din colectia pistei date
    * foloseste functia `getRunway` pentru a cauta pista in HashMap-uri dupa id
    * daca a gasit pista, foloseste metoda `getAirplane` din clasa Runway pentru a extrage primul avion ca prioritate
    * in functie de statusul curent al avionului extras (WAITING_FOR_TAKEOFF sau WAITING_FOR_LANDING):
        * modifica statusul avionului in 'DEPARTED' sau 'LANDED'
        * modifica ora la care a aterizat/decolat 
        * modifica ora la care pista devine disponibila (timpul actual + 5 minute pentru un avion care decoleaza, respectiv timpul actual + 10 minute pentru un avion care aterizeaza)
    * daca se incearca o manevra la un timestamp la care pista este inutilizabila, arunca exceptia `UnavailableRunwayException` (exceptia e aruncata in clasa `Runway` de metoda `getAirplane`)
* `public Runway<?> getRunway(String runwayId)` - cauta in ambele HashMap-uri si returneaza pista cu id-ul dat ca parametru

## Main
Reprezinta punctul de intrare al aplicatiei. Responsabilitatea sa principala este de a citi comenzile din fisierul de intrare (input.in), de a le parsa si de a apela metodele din clasa FlightsManager pentru a executa aceste comenzi.

#### <ins> Atribute </ins> 
* nu are atribute, intucat am incercat sa incarc cat mai putin clasa, asa cum este sugerat in enunt

#### <ins> Metode </ins> 
* `public static void main(String[] args)` - metoda principala a programului
    * deschide fisierul de intrare corespunzator testului
    * creeaza un obiect de tipul `FlightsManager` pentru a gestiona comenzile primite
    * citeste comezile din fisirelul de intrar folosind `Scanner`
    * foloseste un `switch` pentru a simula meniul de comenzi
    * apeleaza metodele din `FlightsManager` corespunzatoare pentru fiecare comanda, prin intermediul obiectului `flightsManager`
    * gestioneaza exceptiile specifice:
        * `IncorrectRunwayException`: atunci cand un avion este alocat unei piste incompatibile
        * `UnavailableRunwayException`: atunci cand se incearca o manevra pe o pista ocupata
    * scrie iesirile relevante in fisiere specifice pentru fiecare comanda, conform cerintei (informatii despre piste, zboruri sau exceptii)
    * inchide resursele (fisierele sau obiecte de tip Scanner) in blocul finally si in blocul switch

## _Enum-uri:_
### AirplaneStatus
Reprezinta statusul unui avion:

* `WAITING_FOR_TAKEOFF`: avionul asteapta permisiunea de decolare
* `WAITING_FOR_LANDING`: avionul asteapta permisiunea de aterizare
* `DEPARTED`: avionul a decolat
* `LANDED`: avionul a aterizat

### RunwayStatus
Reprezinta statusul unei piste:

* `FREE`: pista este utilizabila
* `OCCUPIED`: pista este inutilizabila (este ocupata de o manevra)

## _Exceptii:_
### IncorrectRunwayException
Este aruncata atunci cand un avion este alocat unei piste incompatibile (de exemplu, un avion care vrea sa decoleze e alocat unei piste de aterizare sau invers).

### UnavailableRunwayException
Este aruncata atunci cand se incearca efectuarea unei manevre pe o pista ocupata.

## Funtionalitati/Comenzi

| **Comanda**               | **Descriere**                                                                                          | **Exemplu**                                                                                     |
|---------------------------|------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------|
| `add_runway_in_use`       | Creeaza o pista si o adauga in sistem.                                                              | `00:00:01 - add_runway_in_use - Bravo - landing - narrow body`                            |
| `allocate_plane`          | Creeaza un avion si il aloca unei piste compatibile.                                                | `01:00:00 - allocate_plane - wide body - Airbus A380 - W43140 - Bologna - Bucharest - 01:30:00 - Alpha` |
| `permission_for_maneuver` | Permite decolarea sau aterizarea unui avion de pe o pista data.                               | `01:38:00 - permission_for_maneuver - Alpha`                                                |
| `runway_info`             | Genereaza un fisier cu descrierea pistei cu id-ul dat.                      | `01:06:00 - runway_info - Alpha`                                                          |
| `flight_info`             | Genereaza un fisier cu descrierea avionului cu id-ul zborului dat.                                 | `01:09:00 - flight_info - KL1337`                                                             |
| `exit`                    | Incheie executia programului si inchide toate resursele.                                          | `23:30:00 - exit`                                                                             |

## Colectiile folosite

### 1. `PriorityQueue<T> airplanes`: colectie de avioane pentru o pista

Am folosit PriorityQueue pentru a mentine avioanele in ordinea corecta pentru aterizare sau decolare. Prioritatea este determinata de:
* Urgenta: avioanele care aterizeaza si au o urgenta au prioritatea cea mai mare.
* Timpul dorit de aterizare/decolare: dupa urgenta, avioanele sunt adaugate in ordine crescatoare, dupa timpul dorit de aterizare/decolare.

Am ales `PriorityQueue`, pentru:
* **Mentinerea automata a ordinii**: aveam nevoie de adaugarea unui avion in colectie pe baza prioritatii (pentru comanda 'allocate_plane') si de extragerea primului avion ca prioritate (pentru comanda 'permission_for_maneuver'), deci utilizarea unui PriorityQueue mi s-a parut cea mai naturala si fireasca. Datorita comparatorilor definiti in clasa Runway, nu trebuie sa sortez manual lista de avioane, ordinea fiind mentinuta automat in PriorityQueue.
* **Eficienta**: avioanele sunt adaugate (offer) sau extrase (poll) intr-un mod eficient, orinea prioritatii mentinandu-se permanent.

### 2. `HashMap<String, Runway<WideBodyAirplane>> wideRunways` si `HashMap<String, Runway<NarrowBodyAirplane>> narrowRunways`: colectiile de piste din aeroport

Am folosit doua HashMap-uri separate, pentru pistele care accepta avioane WideBody, respectiv pentru cele care accepta NarrowBody, astfel incat sa evit warning-urile legate de cast-uri si sa pastrez claritatea codului. Daca as fi folosit un singur `HashMap<String, Runway<? extends Airplane>>`, ar fi fost nevoie de verificari suplimentare cu instanceof, ceea ce ar fi facut codul mai greu de citit si de intretinut + eventuale erori si warning-uri la cast-uri.

Am ales aceste `HashMap-uri`, pentru:
* **Eficienta**: operatiile de inserare si cautare au complexitate O(1) si se realizeaza dupa id. De asemenea, HashMap-ul mi s-a parut cea mai buna varianta, intrucat nu am nevoie ca pistele sa fie sortate dupa un anumit criteriu, ma intereseaza doar sa am acces rapid la ele.
* **Siguranta tipurilor**: prin folosirea genericitatii, ma asigur ca pistele accepta doar tipul corect de avioane (wide body sau narrow body).
* **Claritate**: fiecare tip de pista e gestionat separat, ceea ce elimina necesitatea de a verifica manual compatibilitatea la fiecare accesare.

### 3. `HashMap<String, Airplane> airplanes`: colectia cu toate avioanele din aeroport
Aceasta colectie pastreaza toate avioanele gestionate de sistem, indiferent daca ele sunt inca pe o pista sau daca au finalizat manevra de aterizare sau decolare. Motivul principal pentru care am folosit aceasta colectie este sa pot afisa informatii despre orice avion, inclusiv despre cele care nu mai sunt in coada unei piste.

Am ales `HashMap`, pentru:

* **Eficienta**: operatiile de inserare si cautare au complexitate O(1) si se realizeaza dupa id. De asemenea, HashMap-ul mi s-a parut cea mai buna varianta, intrucat nu am nevoie ca avioanele sa fie sortate dupa un anumit criteriu, ma intereseaza doar sa am acces rapid la ele.
