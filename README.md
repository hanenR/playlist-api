# Music Playlist Management API

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 4.0.10](https://img.shields.io/badge/Spring%20Boot-4.0.10-brightgreen)
![Maven](https://img.shields.io/badge/build-Maven-blue)

API REST de gestion de playlists musicales : catalogue de morceaux, playlists ordonnées, lecture aléatoire, recommandations, export et lecteur de musique global.

## 1. Présentation

**Problématique** : organiser un catalogue de morceaux en playlists, en contrôler l'ordre, en proposer de nouveaux titres pertinents et simuler leur lecture.

**Objectif** : fournir une API documentée (OpenAPI) couvrant tout le cycle de vie d'une playlist, de sa création à sa lecture.

## 2. Fonctionnalités

- CRUD des chansons (filtre par genre / artiste, pagination) et des playlists (nom unique).
- Gestion du contenu : ajout (fin ou position donnée), suppression, déplacement, réordonnancement complet.
- Mélange avec 3 stratégies : `RANDOM`, `SMART` (évite deux fois le même artiste de suite), `GENRE_BALANCED`. Aperçu par défaut, enregistré avec `apply=true`.
- Recommandations notées et justifiées (genre, genres compatibles, artiste).
- Export `json`, `csv`, `m3u`.
- Lecteur global : charger, play, pause, stop, next, previous, mode de répétition `NONE` / `ALL` / `ONE`.
- Workflow `quick-start` : créer + compléter par recommandations + mélanger + lire en un appel.
- Gestion d'erreurs uniforme (`ErrorResponse`), verrouillage optimiste sur les playlists, console H2.

## 3. Stack technique

| Technologie | Utilisation |
|---|---|
| Java 21 | Langage |
| Spring Boot 4.0.10 (`webmvc`, `data-jpa`) | Framework web et persistance |
| H2 (en mémoire) + console H2 | Base de données de développement |
| springdoc-openapi 3.0.3 | Swagger UI / OpenAPI |
| Lombok | Réduction du code répétitif |
| Maven (wrapper `mvnw`) | Build |
| JUnit 5 / Spring Boot Test | Tests |

## 4. Architecture

Architecture en couches classique, avec un domaine riche (la logique de la playlist est dans l'agrégat `Playlist`).

```
fr.natixis.playlist_api
├── controller/       Endpoints REST (Songs, Playlists, Player, Catalog, Workflows)
├── service/          Logique applicative, transactions, orchestration
├── domain/           Entités JPA : Song, Playlist (agrégat racine), PlaylistEntry
├── repository/       Spring Data JPA
├── dto/              Records de requête / réponse (validation Bean Validation)
├── mapper/           Entités <-> DTO
├── shuffle/          Stratégies de mélange + registre
├── recommendation/   Moteur de recommandation à base de règles pondérées
├── export/           Exporteurs json / csv / m3u + registre
├── player/           Lecteur global thread-safe (ReentrantLock)
├── exception/, error/  Exceptions métier et GlobalExceptionHandler
└── config/           AppConfig, PlaylistProperties
```

`PlaylistWorkflowService` orchestre le scénario `quick-start` : création transactionnelle (`PlaylistService.createWithSongs`), chargement dans le lecteur, puis lecture éventuelle. Il n'est volontairement pas `@Transactional`.

## 5. Design Patterns et principes

| Pattern | Rôle | Exemple |
|---|---|---|
| Strategy | Algorithmes de mélange interchangeables | `ShuffleStrategy` : `RandomShuffleStrategy`, `SmartShuffleStrategy`, `GenreBalancedShuffleStrategy` |
| Strategy / règles pondérées | Calcul du score de recommandation | `ScoringRule` : `GenreMatchRule`, `GenreCompatibilityRule`, `ArtistAffinityRule`, agrégées par `Recommender` |
| Registry | Sélection d'une implémentation par clé | `ShuffleStrategyRegistry`, `ExporterRegistry` (format -> `PlaylistExporter`) |
| Facade | Point d'entrée unique pour un scénario multi-étapes | `PlaylistWorkflowService.quickStart` |
| Aggregate / Repository / DTO | Cohérence du domaine, accès aux données, contrat d'API | `Playlist` + `PlaylistEntry`, `PlaylistRepository`, records `dto.*` |

Principes : injection de dépendances par constructeur ; Open/Closed (ajouter un exporteur, une stratégie ou une règle = ajouter un bean) ; responsabilité unique par couche.

## 6. Base de données

- **SGBD** : H2 en mémoire (version fournie par Spring Boot), profil `dev`.
- **URL** : `jdbc:h2:mem:playlists;DB_CLOSE_DELAY=-1`, utilisateur `sa`, mot de passe vide.
- **Schéma** : généré par Hibernate (`ddl-auto: create-drop`) ; aucun outil de migration (Flyway/Liquibase) n'est présent.
- **Données initiales** : `src/main/resources/data.sql` (30 chansons, 10 artistes, 7 genres), chargé au démarrage.
- **Console H2** : http://localhost:8080/h2-console (JDBC URL ci-dessus).

```
song (id, title, artist, genre, duration_seconds, release_year)
playlist (id, name UNIQUE, description, created_at, updated_at, version)
playlist_entry (id, playlist_id -> playlist, song_id -> song, position)
    UNIQUE (playlist_id, song_id)
```

Relations : `Playlist` 1—N `PlaylistEntry` N—1 `Song` (une chanson n'apparaît qu'une fois par playlist).

## 7. Prérequis

- JDK 21
- Maven 3.9+ (ou le wrapper fourni `mvnw` / `mvnw.cmd`)
- Aucune base externe à installer

## 8. Installation et démarrage

```bash
git clone <url-du-depot>
cd playlist-api
./mvnw clean package -DskipTests      # Windows : mvnw.cmd clean package -DskipTests
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## 9. Configuration

Fichier : `src/main/resources/application-dev.yml`.

| Paramètre | Valeur actuelle |
|---|---|
| `spring.datasource.url` | `jdbc:h2:mem:playlists;DB_CLOSE_DELAY=-1` |
| `spring.datasource.username` / `password` | `sa` / (vide) |
| `server.port` | `8080` |
| `spring.jpa.hibernate.ddl-auto` | `create-drop` |
| `springdoc.swagger-ui.path` | `/swagger-ui.html` |
| `playlist.compatible-genres` | Genres voisins utilisés par les recommandations (ex. `rock: [metal, blues]`) |

Surcharge possible en ligne de commande, par exemple : `-Dspring-boot.run.arguments=--server.port=9090`.

## 10. Documentation API (Swagger)

Springdoc est présent dans le `pom.xml`. Après démarrage avec le profil `dev` :

- Swagger UI : http://localhost:8080/swagger-ui.html
- OpenAPI JSON : http://localhost:8080/v3/api-docs (chemin par défaut de springdoc)

## 11. Exemples d'utilisation

Aucun en-tête d'authentification (pas de sécurité). `Content-Type: application/json` pour les requêtes avec corps. Erreurs au format `ErrorResponse` (`timestamp`, `status`, `error`, `message`, `path`, `details`).

| Méthode | URL | Description | Codes |
|---|---|---|---|
| GET | `/api/songs?genre=rock&artist=...&page=0&size=20` | Lister les chansons | 200 |
| POST | `/api/songs` | Créer une chanson | 201, 400 |
| POST | `/api/playlists` | Créer une playlist | 201, 400, 409 (nom déjà pris) |
| POST | `/api/playlists/{id}/songs` | Ajouter une chanson | 201, 400, 404, 409 (déjà présente) |
| POST | `/api/playlists/{id}/shuffle?strategy=SMART&apply=false` | Mélanger (aperçu) | 200, 400, 404 |
| GET | `/api/playlists/{id}/recommendations?limit=5` | Recommandations (1 à 50) | 200, 400, 404 |
| GET | `/api/playlists/{id}/export?format=csv` | Exporter (`json`, `csv`, `m3u`) | 200, 400, 404 |
| POST | `/api/player/load`, `/play`, `/pause`, `/stop`, `/next`, `/previous` | Contrôler le lecteur | 200, 404, 409 (état invalide) |
| PUT | `/api/player/mode` | Mode de répétition | 200, 400 |
| POST | `/api/workflows/quick-start` | Créer + recommander + lire | 200, 400, 404, 409 |

Les autres endpoints (PUT/DELETE des chansons et playlists, `/songs/{songId}/position`, `/order`, `GET /api/shuffle-strategies`, `GET /api/export-formats`) sont détaillés dans Swagger.

```bash
# Créer une playlist
curl -X POST http://localhost:8080/api/playlists -H "Content-Type: application/json" \
  -d '{"name":"Soirée rock","description":"Sélection du vendredi"}'

# Ajouter la chanson 1
curl -X POST http://localhost:8080/api/playlists/1/songs -H "Content-Type: application/json" \
  -d '{"songId":1}'

# Démarrage rapide : 2 chansons de départ + 3 recommandations, mélange SMART, lecture
curl -X POST http://localhost:8080/api/workflows/quick-start -H "Content-Type: application/json" \
  -d '{"name":"Quick mix","seedSongIds":[1,4],"recommendationCount":3,"shuffleStrategy":"SMART","autoPlay":true}'
```

Réponse de `quick-start` (extrait) : `{"playlist":{"id":..,"name":"Quick mix","songCount":5,"songs":[{"position":0,"song":{...}}]},"player":{"status":"PLAYING","index":0,"queueSize":5,"repeatMode":"NONE",...}}`

## 12. Résultat attendu

- Application sur http://localhost:8080, base H2 initialisée avec 30 chansons.
- Swagger UI accessible, endpoints `/api/songs`, `/api/playlists`, `/api/player`, `/api/workflows` opérationnels.

**Scénario** : 
lister les chansons -> créer une playlist -> y ajouter des titres -> demander des recommandations -> mélanger avec `apply=true` -> charger dans le lecteur -> `play` -> exporter en `m3u`.

