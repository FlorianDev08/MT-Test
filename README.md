# Spring Boot 4 Multi-Tenancy Projekt mit Liquibase

Ein Spring Boot 4 Projekt (Maven) mit Multi-Tenancy (Database-per-Tenant), wobei jeder Kontinent eine eigene Datenbank erhält. REST-API für Kauf-Daten, Liquibase für Schema-Migrationen, H2 als Test-Datenbank.

## Architektur-Überblick

```mermaid
graph TD
    A[REST Client] -->|X-Tenant-ID Header| B[TenantFilter]
    B --> C[TenantContext ThreadLocal]
    C --> D[PurchaseController]
    D --> E[PurchaseService]
    E --> F[PurchaseRepository]
    F --> G[MultiTenantRoutingDataSource]
    G -->|africa| H1[(H2: Africa DB)]
    G -->|antarctica| H2[(H2: Antarctica DB)]
    G -->|asia| H3[(H2: Asia DB)]
    G -->|europe| H4[(H2: Europe DB)]
    G -->|north_america| H5[(H2: North America DB)]
    G -->|south_america| H6[(H2: South America DB)]
    G -->|oceania| H7[(H2: Oceania DB)]
```

### Tenants (Kontinente)
| Tenant-ID       | Kontinent      |
|----------------|----------------|
| `africa`       | Afrika         |
| `antarctica`   | Antarktis      |
| `asia`         | Asien          |
| `europe`       | Europa         |
| `north_america`| Nordamerika    |
| `south_america`| Südamerika     |
| `oceania`      | Ozeanien       |

### REST-API Endpoints
| Methode | Pfad                | Beschreibung              |
|---------|---------------------|---------------------------|
| `GET`   | `/api/purchases`    | Alle Käufe abrufen        |
| `GET`   | `/api/purchases/{id}` | Kauf nach ID abrufen    |
| `POST`  | `/api/purchases`    | Neuen Kauf anlegen        |
| `PUT`   | `/api/purchases/{id}` | Kauf aktualisieren      |
| `DELETE`| `/api/purchases/{id}` | Kauf löschen            |

> [!IMPORTANT]
> Jeder API-Request benötigt den Header `X-Tenant-ID` (z.B. `europe`, `asia`), um die richtige Datenbank auszuwählen.

## Proposed Changes

### Projekt-Grundstruktur

#### [NEW] [pom.xml](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/pom.xml)
Maven POM mit Spring Boot 4.0.6 Parent und folgenden Dependencies:
- `spring-boot-starter-web` — REST-API
- `spring-boot-starter-data-jpa` — JPA / Hibernate
- `spring-boot-starter-validation` — Bean Validation
- `liquibase-core` — Liquibase
- `com.h2database:h2` — H2 Datenbank (runtime)
- `spring-boot-starter-test` — Tests
- Java 17 als Ziel

---

### Konfiguration

#### [NEW] [application.yml](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/resources/application.yml)
Konfiguration für alle 7 Tenant-Datenbanken (H2 file-based für Persistenz):
```yaml
app:
  tenants:
    - id: africa
      url: jdbc:h2:file:./data/africa;DB_CLOSE_DELAY=-1
    - id: antarctica
      url: jdbc:h2:file:./data/antarctica;DB_CLOSE_DELAY=-1
    - id: asia
      url: jdbc:h2:file:./data/asia;DB_CLOSE_DELAY=-1
    - id: europe
      url: jdbc:h2:file:./data/europe;DB_CLOSE_DELAY=-1
    - id: north_america
      url: jdbc:h2:file:./data/north_america;DB_CLOSE_DELAY=-1
    - id: south_america
      url: jdbc:h2:file:./data/south_america;DB_CLOSE_DELAY=-1
    - id: oceania
      url: jdbc:h2:file:./data/oceania;DB_CLOSE_DELAY=-1
  default-tenant: europe
```
- `spring.liquibase.enabled=false` — Liquibase Auto-Config deaktiviert (wird manuell gesteuert)
- `spring.jpa.hibernate.ddl-auto=none` — Schema wird ausschließlich von Liquibase verwaltet

---

### Liquibase

#### [NEW] [db.changelog-master.xml](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/resources/db/changelog/db.changelog-master.xml)
Master-Changelog, der auf den Tabellen-Changelog verweist.

#### [NEW] [001-create-purchase-table.xml](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/resources/db/changelog/changes/001-create-purchase-table.xml)
Erstellt die Tabelle `purchase` mit folgenden Spalten:

| Spalte            | Typ            | Beschreibung                    |
|-------------------|----------------|---------------------------------|
| `id`              | BIGINT (PK)    | Auto-Inkrement                  |
| `customer_name`   | VARCHAR(255)   | Name des Kunden                 |
| `customer_email`  | VARCHAR(255)   | E-Mail des Kunden               |
| `product_name`    | VARCHAR(255)   | Produktbezeichnung              |
| `quantity`        | INT            | Menge                           |
| `price_per_unit`  | DECIMAL(10,2)  | Einzelpreis                     |
| `total_price`     | DECIMAL(12,2)  | Gesamtpreis                     |
| `purchase_date`   | TIMESTAMP      | Kaufdatum                       |
| `currency`        | VARCHAR(3)     | Währung (ISO 4217)              |
| `continent`       | VARCHAR(50)    | Kontinent (redundant für Abfragen)|
| `created_at`      | TIMESTAMP      | Erstellungszeitpunkt            |
| `updated_at`      | TIMESTAMP      | Aktualisierungszeitpunkt        |

---

### Multi-Tenancy Infrastruktur

#### [NEW] [TenantContext.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/multitenancy/TenantContext.java)
`ThreadLocal`-basierter Kontext zum Speichern der aktuellen Tenant-ID pro Request-Thread.

#### [NEW] [TenantFilter.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/multitenancy/TenantFilter.java)
Servlet-Filter (`OncePerRequestFilter`), der den `X-Tenant-ID`-Header ausliest und in den `TenantContext` setzt. Gibt 400 Bad Request zurück, wenn der Header fehlt oder ungültig ist.

#### [NEW] [MultiTenantRoutingDataSource.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/multitenancy/MultiTenantRoutingDataSource.java)
Erbt von `AbstractRoutingDataSource`. `determineCurrentLookupKey()` liest die Tenant-ID aus dem `TenantContext`.

#### [NEW] [TenantDataSourceProperties.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/config/TenantDataSourceProperties.java)
`@ConfigurationProperties`-Klasse zum Binden der Tenant-Konfiguration aus `application.yml`.

#### [NEW] [DataSourceConfig.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/config/DataSourceConfig.java)
Erstellt für jeden Tenant eine H2-DataSource und konfiguriert die `MultiTenantRoutingDataSource` mit der Map aller Tenants.

#### [NEW] [LiquibaseConfig.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/config/LiquibaseConfig.java)
Iteriert beim Start über alle Tenant-DataSources und führt die Liquibase-Migrationen auf jeder Datenbank aus. Nutzt `SpringLiquibase` pro Tenant.

---

### Domain / Modell

#### [NEW] [Purchase.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/model/Purchase.java)
JPA-Entity für die `purchase`-Tabelle. Enthält alle Felder aus der Liquibase-Tabellendefinition. Nutzt `@PrePersist` und `@PreUpdate` für Timestamps.

#### [NEW] [PurchaseRepository.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/repository/PurchaseRepository.java)
Spring Data JPA Repository (`JpaRepository<Purchase, Long>`).

---

### Service & REST-API

#### [NEW] [PurchaseService.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/service/PurchaseService.java)
Service-Klasse mit Business-Logik für CRUD-Operationen auf Käufen.

#### [NEW] [PurchaseController.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/controller/PurchaseController.java)
REST-Controller mit allen CRUD-Endpoints (siehe API-Tabelle oben). Nutzt `@RestController` und `@RequestMapping("/api/purchases")`.

#### [NEW] [PurchaseRequest.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/dto/PurchaseRequest.java)
DTO für eingehende Kauf-Requests mit Bean Validation (`@NotBlank`, `@NotNull`, `@Positive`, etc.).

#### [NEW] [GlobalExceptionHandler.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/exception/GlobalExceptionHandler.java)
`@RestControllerAdvice` für einheitliche Fehlerbehandlung (Validation-Errors, Not-Found, etc.).

---

### Application Entry Point

#### [NEW] [MtTestApplication.java](file:///c:/Users/lcsi-user/Documents/Test/MT-Test/src/main/java/com/example/mttest/MtTestApplication.java)
Spring Boot Hauptklasse mit `@SpringBootApplication`.

---

## Projektstruktur (Übersicht)

```
MT-Test/
├── pom.xml
├── src/
│   └── main/
│       ├── java/com/example/mttest/
│       │   ├── MtTestApplication.java
│       │   ├── config/
│       │   │   ├── DataSourceConfig.java
│       │   │   ├── LiquibaseConfig.java
│       │   │   └── TenantDataSourceProperties.java
│       │   ├── multitenancy/
│       │   │   ├── TenantContext.java
│       │   │   ├── TenantFilter.java
│       │   │   └── MultiTenantRoutingDataSource.java
│       │   ├── model/
│       │   │   └── Purchase.java
│       │   ├── repository/
│       │   │   └── PurchaseRepository.java
│       │   ├── service/
│       │   │   └── PurchaseService.java
│       │   ├── controller/
│       │   │   └── PurchaseController.java
│       │   ├── dto/
│       │   │   └── PurchaseRequest.java
│       │   └── exception/
│       │       └── GlobalExceptionHandler.java
│       └── resources/
│           ├── application.yml
│           └── db/changelog/
│               ├── db.changelog-master.xml
│               └── changes/
│                   └── 001-create-purchase-table.xml
```

## Verification Plan

### Automated Tests
1. **Maven Build:** `mvn clean compile` — Prüft, ob das Projekt kompiliert
2. **Application Start:** `mvn spring-boot:run` — Prüft, ob die Anwendung startet und Liquibase alle 7 Datenbanken migriert
3. **REST-API Test via cURL:**
   ```bash
   # Kauf in Europa anlegen
   curl -X POST http://localhost:8080/api/purchases \
     -H "Content-Type: application/json" \
     -H "X-Tenant-ID: europe" \
     -d '{"customerName":"Max Mustermann","customerEmail":"max@example.de","productName":"Laptop","quantity":1,"pricePerUnit":999.99,"currency":"EUR"}'

   # Käufe in Europa abrufen
   curl http://localhost:8080/api/purchases -H "X-Tenant-ID: europe"

   # Käufe in Asien abrufen (sollte leer sein)
   curl http://localhost:8080/api/purchases -H "X-Tenant-ID: asia"
   ```

### Manual Verification
- H2-Console (falls aktiviert) zur Überprüfung der Tabellenstruktur in jeder Datenbank
- Log-Output beim Start zeigt Liquibase-Migration für alle 7 Datenbanken

