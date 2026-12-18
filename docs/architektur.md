# Architektur – Einkaufli

## Projektdefinition

Einkaufli ist ein kleiner Supermarkt-Webshop. Kundinnen und Kunden sehen Lebensmittel, legen sie in den Warenkorb, wählen ein Lieferfenster und bestellen. Die Bestellung reserviert den Bestand im Lager über Kafka.

## Services und Aufgaben

| Service | Aufgabe | Datenbank | Port |
|---|---|---|---|
| `discovery` | Eureka Service Discovery | – | 8761 |
| `gateway` | Einziger Einstiegspunkt, Routing, Authentisierung | – | 8080 |
| `product-service` | Produkte: Name, Kategorie, Preis, Einheit | PostgreSQL | 8081 |
| `cart-service` | Warenkorb: Produkte hinzufügen und entfernen, Summe | PostgreSQL | 8082 |
| `order-service` | Bestellungen anlegen, Status verwalten | PostgreSQL | 8083 |
| `inventory-service` | Lagerbestand und Reservierungen | PostgreSQL | 8084 |
| `delivery-service` | Lieferfenster anbieten und buchen | PostgreSQL | 8085 |
| `frontend` | Produktliste, Warenkorb, Checkout, Bestellstatus (React) | – | 3000 |

## Architekturskizze

```mermaid
flowchart LR
    FE[Frontend] --> GW[Gateway]
    GW -. registriert/findet .-> EU[(Eureka)]
    GW --> PS[product-service]
    GW --> CS[cart-service]
    GW --> OS[order-service]
    GW --> DS[delivery-service]
    GW --> IS[inventory-service]
    CS -- Feign --> PS
    OS -- Feign --> CS
    OS -- "Feign + Circuit Breaker" --> DS
    OS -- "order-created" --> K{{Kafka}}
    K -- "order-created" --> IS
    IS -- "stock-reserved" --> K
    K -- "stock-reserved" --> OS
    PS --- PDB[(product-db)]
    CS --- CDB[(cart-db)]
    OS --- ODB[(order-db)]
    IS --- IDB[(inventory-db)]
    DS --- DDB[(delivery-db)]
```

## Bestelldurchlauf

1. Das Frontend schickt `POST /orders` an das Gateway.
2. Das Gateway findet den `order-service` über Eureka und leitet weiter.
3. Der `order-service` liest den Warenkorb per Feign beim `cart-service`.
4. Der `order-service` bucht per Feign beim `delivery-service` ein Lieferfenster (mit Circuit Breaker).
5. Die Bestellung wird gespeichert (Status `CREATED`) und das Ereignis `order-created` auf Kafka gesendet.
6. Der `inventory-service` empfängt das Ereignis, reserviert den Bestand und sendet `stock-reserved`.
7. Der `order-service` setzt den Status auf `CONFIRMED`.

**Fehlerfall:** Ist der `delivery-service` nicht erreichbar oder zu langsam, greift der Fallback. Die Bestellung wird trotzdem angelegt, mit Status `SLOT_PENDING`.

## Begründung der Datenbankwahl

- **Eine Datenbank pro Service:** Die Services bleiben unabhängig. Kein Service greift direkt auf die Daten eines anderen zu, nur über REST oder Kafka.
- **PostgreSQL:** Produkte, Bestellungen und Bestände sind strukturierte, relationale Daten. Transaktionen sind wichtig, etwa beim Reservieren von Bestand.
- *(Optional: Redis für den Warenkorb, weil er nur temporäre Daten enthält. Falls ihr das wählt, hier begründen.)*

## Wichtige Entscheide

- **Kafka statt REST zum Lager:** Die Bestellung muss nicht warten, bis das Lager antwortet. Fällt das Lager aus, gehen die Ereignisse nicht verloren.
- **Circuit Breaker zum Lieferservice:** Ein langsamer Lieferservice soll keine Bestellungen blockieren.
- **Authentisierung nur am Gateway:** Die Services sind nur intern erreichbar.

## REST-Schnittstelle cart-service

`customerId` ist ein beliebiger Text, der den Warenkorb benennt (z. B. `anna`).

| Methode | Pfad | Body | Antwort |
|---|---|---|---|
| `GET` | `/cart/{customerId}` | – | 200, Warenkorb (leer: `items: []`, `total: 0`) |
| `POST` | `/cart/{customerId}/items` | `{ "productId": 1, "quantity": 2 }` | 200, Warenkorb; 400 bei Menge ≤ 0; 404 wenn Produkt unbekannt |
| `DELETE` | `/cart/{customerId}/items/{productId}` | – | 200, Warenkorb; 404 wenn nicht im Warenkorb |
| `DELETE` | `/cart/{customerId}` | – | 204, Warenkorb geleert (ruft der order-service nach der Bestellung auf) |

Warenkorb-JSON: `{ "customerId": "anna", "items": [ { "productId": 1, "productName": "Milch", "price": 1.60, "quantity": 2, "subtotal": 3.20 } ], "total": 3.20 }`

Name und Preis holt der cart-service beim Hinzufügen per Feign von `GET /products/{id}` (product-service) und speichert sie mit.

## REST-Schnittstelle product-service

| Methode | Pfad | Body | Antwort |
|---|---|---|---|
| `GET` | `/products` | – | 200, Liste aller Produkte |
| `GET` | `/products/{id}` | – | 200, Produkt; 404 wenn unbekannt (wird vom cart-service per Feign aufgerufen) |
| `POST` | `/products` | `{ "name": "Milch", "category": "Milchprodukte", "price": 1.85, "unit": "Liter" }` | 201, neues Produkt; 400 bei leerem Namen oder Preis ≤ 0 |
| `PUT` | `/products/{id}` | wie `POST` | 200, geändertes Produkt; 400 bei ungültigen Daten; 404 wenn unbekannt |
| `DELETE` | `/products/{id}` | – | 204; 404 wenn unbekannt |

Produkt-JSON: `{ "id": 1, "name": "Milch", "category": "Milchprodukte", "price": 1.85, "unit": "Liter" }`

Bei leerer Datenbank legt der `DataSeeder` beim Start fünf Produkte an (Milch, Brot, Äpfel, Eier, Tomaten). Die Tabelle erzeugt Hibernate aus der Entity `Product` (`ddl-auto: update`), deshalb braucht es kein Flyway. Swagger UI: http://localhost:8081/swagger-ui.html
