# TP Livres — Méthodologie de tests

Application de gestion de liste de livres (Spring Boot + Kotlin) en architecture hexagonale,
support du TP du cours *Méthodologie de tests et tests unitaires* (Mastère 2 Ynov).

Un livre a un **titre** et un **auteur** (non vides), et peut être **réservé**. Trois actions :

| Route | Description |
| --- | --- |
| `GET /books` | Liste tous les livres triés par titre, avec leur disponibilité (`reserved`) |
| `POST /books` | Crée un livre (`{"title": "...", "author": "..."}`) → 201, ou 400 si invalide |
| `POST /books/{title}/reserve` | Réserve un livre → 204, 404 si inconnu, 409 si déjà réservé |

## Architecture

```
src/main/kotlin/com/xenfroz/books
├── domain                  # cœur métier, aucune dépendance externe
│   ├── model               # Book
│   ├── usecase             # BookUseCase
│   └── port                # BookRepository (interface)
└── infrastructure
    ├── application         # déclaration des use cases en beans Spring
    ├── driving/controller  # BookController + BookDTO (REST)
    └── driven/postgres     # BookDAO (NamedParameterJdbcTemplate)
```

Le schéma de la base est géré par **Liquibase** (`src/main/resources/db`).

## Suites de test

| Commande | Suite | Outils |
| --- | --- | --- |
| `./gradlew test` | Tests unitaires du domaine (TDD) + property-based | Kotest, MockK, kotest-property |
| `./gradlew testIntegration` | Controller (`@WebMvcTest` + springmockk) et DAO (PostgreSQL réel) | MockMvc, Testcontainers |
| `./gradlew testComponent` | Tests de composants Gherkin sur l'app complète | Cucumber, RestAssured, Testcontainers |
| `./gradlew testArchitecture` | Vérification de l'architecture hexagonale | ArchUnit |
| `./gradlew detekt` | Lint Kotlin (config `config/detekt.yml`) | Detekt |
| `./gradlew jacocoTestReport` | Couverture de code (unitaires + intégration) | JaCoCo |
| `./gradlew pitest` | Tests de mutation sur le domaine | PIT |

Les rapports sont générés dans `build/reports/`.

## CI/CD

Le workflow GitHub Actions (`.github/workflows/ci.yml`) enchaîne : build, tests unitaires,
intégration, composants, architecture, detekt, rapport JaCoCo, tests de mutation PIT,
publication des résultats de tests et upload des rapports.

## Lancer l'application en local

```bash
docker compose up -d          # démarre PostgreSQL
./gradlew bootRun             # démarre l'API sur http://localhost:8080
```

## Tests de performance (k6)

```bash
k6 run perf/index.js --config perf/config.json
```

Le scénario exécute aléatoirement des créations de livres et des récupérations de liste
(50 req/s pendant 10 s, seuils : <1 % d'erreurs, p95 < 50 ms).

## Tests end-to-end (Cypress)

Le spec `e2e/books.cy.ts` est à copier dans `cypress/e2e/` du projet front Angular fourni
(adapter les sélecteurs au HTML réel) : création d'un livre puis vérification dans la liste,
et refus d'un livre avec champs vides.
