# Testing – Einkaufli

Alle Tests laufen mit einem Befehl im Projektordner: `./mvnw verify`. Den JaCoCo-Bericht findet man danach pro Service unter `<service>/target/site/jacoco/index.html`.

## product-service

| Testklasse | Art | Was sie prüft |
|---|---|---|
| `ProductServiceTest` | Unit (Mockito) | Lesen, Erstellen, Ändern, Löschen; unbekannte id → 404; Preis 0, negativ oder leer und leerer Name werden abgelehnt und nicht gespeichert |
| `ProductControllerTest` | Web-Schicht (`@WebMvcTest`) | URLs, Statuscodes 200/201/204/400/404, JSON-Felder `id`, `name`, `price` für den cart-service |
| `DataSeederTest` | Unit (Mockito) | Seed-Produkte nur bei leerer Datenbank |
| `ProductIntegrationTest` | Integration (`@SpringBootTest`, H2) | Ganzer Weg HTTP → Controller → Service → Datenbank, ohne Mocks |

**Mit KI erstellt (Claude Code):** `Product`, `ProductRepository`, `ProductRequest`, `ProductResponse`, `ProductService`, `ProductController`, `DataSeeder` und die vier Testklassen. Die Tests für `ProductService` und `ProductController` wurden zuerst geschrieben und waren rot, danach kam die Implementierung. Alle Assertions hat Fabian gelesen und überprüft.

**Gegenprobe:** In `ProductService.validate()` wurde `<= 0` zu `< 0` geändert. Danach waren `createWithPriceZeroIsRejected` und `updateWithPriceZeroIsRejected` rot. Die Änderung wurde zurückgesetzt.

**JaCoCo:** 98 % Instruction Coverage (29 Tests).
