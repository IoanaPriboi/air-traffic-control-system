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
Modeleaza caracteristicile unui avion.

##### Atribute

##### Metode

### WideBodyAirplane si NarrowBodyAirplane

### Runway

### FlightsManager

### Main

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

