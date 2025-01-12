[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/tCLXqlpe)
# Tema 2 POO | Air Traffic Control System

## Idee generala
Aplicatia modeleaza un sistem de Air Traffic Control pentru un aeroport din Bucuresti. Acesta primeste comenzi de la un operaotr uman care comunica cu avioanele ce vin sau pleaca. Operatorul utilizeaza un set predefinit de comenzi care permit gestionarea pistelor si avioanelor, scopul principal fiind de a asigura eficienta, corectitudinea si siguranta proceselor de decolare/aterizare.

Pentru elaborarea proiectului am utilizat conceptele esentiale ale OOP (encapsulare, abstractizare, mostenire, polimorfism), precum si exceptii (pentru gestionarea comenzilor eronate si pentru lucrul cu fisierele), colectii eficiente (HashMap si PriorityQueue), genericitate si gestionarea fisierelor I/O. 

## Structura programului
Am structurat proiectul astfel incat sa fie cat mai simplu si intuitiv, pastrand responsabilitatile fiecarei clase bine definite si evitand supraaglomerarea. Pe langa clasele mentionate in enunt, am introdus urmatoarele imbunatatiri pentru o organizare mai clara si eficienta:

* Enum-ul `RunwayStatus`: Acesta reprezinta statusul unei piste ('FREE' sau 'OCCUPIED') intr-un mod intuitiv, similar cu `AirplaneStatus`.
* Clasa `FlightsManager`: Contine implementarea functiilor legate de comenzi, pentru a reduce complexitatea clasei Main.

## Clase:

### Airplane
Clasa abstracta care modeleaza caracteristicile unui avion.

##### Atribute
* private `String model`;               - modelul avionului
* private `String flightId`;            - id-ul zborului
* private `String departureLocation`;   - locatia de plecare
* private `String arrivalLocation`;     - destinatia
* private `LocalTime desiredTime`;      - timpul dorit de decolare/aterizare
* private `LocalTime actualTime`;       - timpul real la care a decolat/aterizat (se actualizeaza cand se da comanda permission_for_maneuver)
* private `AirplaneStatus status`;      - statusul (WAITING_FOR_TAKEOFF, DEPARTED, WAITING_FOR_LANDING, LANDED)
* private `boolean hasEmergency`;       - marcheaza daca avionul are o urgenta (are prioritate la aterizare)


##### Metode
* `public String toString()` - afiseaza informatiile despre avion, in formatul cerut: `<model> - <id> - <plecare> - <destinatie> - <status> - <timpul dorit> - <dacă se aplica: timpul concret>`


### WideBodyAirplane si NarrowBodyAirplane
Cele doua clase sunt derivate din clasa Airplane si reprezinta cele doua tipuri de avioane care pot decola/ateriza pe o pista, in functie de dimensiunile lor.

##### Atribute
* mostenesc atributele clasei parinte

##### Metode
* `public String toString()` - suprascrie metoda `toString` din clasa parinte, adaugand la inceputul descrierii "Wide Body - ", respectiv "Narrow Body - "


### Runway
Gestionează o pista de aterizare sau decolare si este modelata prin genericitate (`Runway<T extends Airplane>`), pentru a accepta doar obiecte de tip `Airplane`: fie `WideBodyAirplane`, fie `NarrowBodyAirplane`.

##### Atribute
* private `String id`;                    - id-ul pistei
* private `String usage`;                 - pentru ce este folosita pista ("landing" sau "takeoff")
* private `LocalTime availableAt`;        - timpul la care pista devine utilizabila
* private `RunwayStatus status`;          - statusul pistei ('FREE' sau 'OCCUPIED')
* private `PriorityQueue<T> airplanes`;   - coada de prioritati cu toate avioanele ce apartin pistei (gestioneaza eficient avioanele in functie de omparatorii definiti)

##### Metode
* `public boolean isAvailable(LocalTime timestamp)` - verifica daca pista  e utilizabila la momentul de timp dat ca parametru (`timestamp`)
* `public void addAirplane(T airplane) throws IncorrectRunwayException` - adauga avionul in coelctia de avioane a pistei
    * arunca exceptia `IncorrectRunwayException` daca avionul dat ca parametru nu respecta tipul pistei (landing sau takeoff), adica daca pista este de decolare, iar avionul vrea sa aterizeze sau invers

* `public Airplane getAirplane(LocalTime timestamp) throws UnavailableRunwayException` - returneaza avionul cu prioritatea cea mai mare din colectia de avioane
    * arunca exceptia `UnavailableRunwayException` daca se incearca extragerea din coada atunci cand pista nu e utilizabila (foloseste functia `isAvailable(LocalTime timestamp)` pentru a verifica)

* `public String getDescription()` - returneaza descriere pistei asa cum e necesar pentru comanda runway_info: `<id> - <status>`, urmat apoi pe cate o linie de descrierea avioanelor programate pe aceasta pista, in ordinea prioritatii lor.
    * foloseste o copie a cozii de avioane pentru a extrage corect fiecare avion in functie de prioritate.

* `public String toString()` - returneaza descriere pistei asa cum se cere in enunt: `<id>`, urmat apoi pe cate o linie de descrierea avioanelor programate pe aceasta pista, in ordinea prioritatii lor.
    * foloseste o copie a cozii de avioane pentru a extrage corect fiecare avion in functie de prioritate.

##### Comparatori
* private `Comparator<T> takeoffComparator()` - comparatorul pentru avioanele care decoleaza
    * prioritatea se face crescator in functie de timpul dorit de decolare al avioanelor
* private `Comparator<T> landingComparator()` - comparatorul pentru avioanele care aterizeaza
    * prioritatea se face in primul rand daca avionul este marcat ca avand o urgenta, si apoi în functie de timpul dorit de aterizare

### FlightsManager

##### Atribute
* 

##### Metode
* 

### Main

##### Atribute
* nu are atribuie

##### Metode
* main

## Enum-uri:
#### AirplaneStatus
#### RunwayStatus

## Exceptii:
#### IncorrectRunwayException

#### UnavailableRunwayException


## Funtionalitati/Comenzi

### 1. 
* 

### 2. 
* 

### 3. 
* 

### 4. 
* 

### 5. 
* 

### 6. 
* 

## Colectiile folosite

