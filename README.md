# 🌍 Tour Backend Platform

Piattaforma backend completa per la gestione di tour turistici, 
sviluppata durante il corso di formazione professionale 
**Programmatore Java Avanzato** (248 ore) presso CGM Consulting.

Progetto reale costruito passo passo: dall'architettura monolitica 
fino ai microservizi, con integrazione di AI generativa.

## 👨‍💻 Sviluppatore
* Carlo Ganci

## 📁 Struttura del progetto

### 🏗️ tour/ — Applicazione Monolitica
Backend monolitico completo con Spring Boot 3. Include tutte le 
funzionalità in un'unica applicazione:
* Gestione utenti, ruoli e autorizzazioni (Spring Security + JWT)
* Registrazione con OTP via email e verifica account
* Gestione password avanzata (scadenza, storico, reset 2-step)
* CRUD completo per Country, Agency, Branch, Tour, Customer
* Sistema prenotazioni con controllo posti e stato automatico
* Sistema pagamenti con voucher, acconti e rimborsi automatici
* Task scheduling automatico (@Scheduled) per gestione stati tour
* Upload immagini con validazione MIME (Apache Tika) e checksum SHA-256
* Generazione PDF di conferma prenotazione (Apache PDFBox)
* QR Code per identificazione prenotazione (ZXing)
* Sistema commenti gerarchici con rating e moderazione
* Caching lato server (@Cacheable)
* JPA Auditing con Spring Security
* Paginazione, filtri dinamici e sorting
* Documentazione API con OpenAPI/Swagger

### 🤖 tour-ai/ — Servizio AI Generativa
Microservizio dedicato all'integrazione con LLM:
* Integrazione Spring AI con Google Gemini
* Generazione automatica tour tramite Prompt Engineering
* API Key Authentication con filtro custom
* Risposta strutturata in JSON

### 🔧 microservices/ — Architettura a Microservizi
Evoluzione del monolite in architettura distribuita con i seguenti servizi:

| Servizio | Descrizione |
|---|---|
| **discovery** | Eureka Server per service discovery |
| **gateway** | API Gateway con JWT Filter centralizzato e Load Balancing |
| **auth-service** | Autenticazione, JWT, Refresh Token, OTP, fingerprinting |
| **agency-service** | Gestione agenzie e paesi |
| **tour-service** | Gestione tour e immagini |
| **booking-service** | Prenotazioni con PDF e QR Code |
| **payment-service** | Pagamenti, rimborsi e report finanziari con CTE |
| **comment-service** | Commenti, moderazione e ban con Liquibase |

## 🛠️ Tecnologie utilizzate

### Backend
* Java 17+, Spring Boot 3, Spring Framework, Maven
* Spring Data JPA, Hibernate, JPQL, query ottimizzate
* Spring Security, JWT (JJWT / Nimbus JOSE), BCrypt
* Spring AI (Google Gemini), RestClient
* Spring Cloud: Eureka, Gateway, Circuit Breaker
* RabbitMQ (Message Broker, Fanout Exchange)
* Liquibase (migrazioni database)

### Database
* MySQL 8.4, SQLite
* Schema ER, relazioni JPA, audit fields

### Tools & DevOps
* Docker e Docker Compose
* Git, GitHub
* JUnit 5, Mockito
* OpenAPI/Swagger
* Postman, DBeaver, IntelliJ IDEA

## ▶️ Come avviarlo

### Prerequisiti
* Java 17+
* Docker e Docker Compose
* Maven

### Monolith
```bash
cd tour
docker-compose up -d
./mvnw spring-boot:run
```

### Microservizi
```bash
# Avvia prima il Discovery Server
cd microservices/discovery
./mvnw spring-boot:run

# Poi il Gateway
cd microservices/gateway
./mvnw spring-boot:run

# Poi gli altri servizi
cd microservices/auth-service
./mvnw spring-boot:run
# ... ripeti per ogni servizio
```

## 📚 Corso
Formazione professionale **Programmatore Java Avanzato**
* Ente: CGM Consulting / Forpiù S.r.l. / Lavoropiù S.p.A.
* Durata: 248 ore (27/10/2025 — 27/02/2026)
* Modalità: Online, 10 partecipanti
