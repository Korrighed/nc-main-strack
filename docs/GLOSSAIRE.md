# Glossaire — notions du projet

Pour chaque notion : définition, équivalent Laravel quand il existe, et où la trouver dans le projet.
Les schémas Mermaid s'affichent dans l'aperçu Markdown d'IntelliJ et sur GitHub.

## Sommaire

1. [Vue d'ensemble : les couches](#1-vue-densemble--les-couches)
2. [Démarrage de l'application](#2-démarrage-de-lapplication)
3. [Build et outillage](#3-build-et-outillage)
4. [Base de données et migrations](#4-base-de-données-et-migrations)
5. [Entités et ORM](#5-entités-et-orm)
6. [Accès aux données](#6-accès-aux-données)
7. [Couches applicatives](#7-couches-applicatives)
8. [Spring : injection et transactions](#8-spring--injection-et-transactions)

## 1. Vue d'ensemble : les couches

Chaque couche ne connaît que sa voisine. Le controller ne voit jamais d'entité ; le repository ne voit jamais de DTO.

```mermaid
flowchart LR
  F[Front Angular] <-->|JSON| C[Controller]
  C <-->|DTO| S[Service]
  S <-->|Entité| R[Repository]
  R <-->|SQL via Hibernate| DB[(PostgreSQL)]
  S -.->|appelle| M[Mapper : Entité ↔ DTO]
```

| Couche | Package | Rôle | Laravel |
|---|---|---|---|
| Controller | `controller/` | Reçoit la requête HTTP, renvoie un DTO | Controller + `routes/api.php` |
| DTO | `dto/` | Forme du JSON échangé avec le front | API Resource (sortie), Form Request (entrée) |
| Service | `service/` | Logique métier, transaction, appelle mapper et repository | Classe de service / Action |
| Mapper | `mapper/` | Convertit entité ↔ DTO | `toArray()` d'une Resource |
| Repository | `repository/` | Lit et écrit les entités en base | Méthodes Eloquent (`Model::where()`) |
| Entité | `entity/` | Une classe = une table, un champ = une colonne | Modèle Eloquent |

Parcours d'une recherche `GET /api/professionals?province=SUD` :

```mermaid
sequenceDiagram
  participant F as Front
  participant C as ProfessionalController
  participant S as ProfessionalService
  participant Sp as ProfessionalSpecifications
  participant R as ProfessionalRepository
  participant DB as PostgreSQL
  participant M as ProfessionalMapper
  F->>C: GET /api/professionals?province=SUD
  C->>S: search(null, null, SUD)
  Note over S: ouvre une transaction (lecture seule)
  S->>Sp: search(null, null, SUD)
  Sp-->>S: Specification (ACTIVE + province = SUD + distinct)
  S->>R: findAll(specification, tri par nom)
  R->>DB: une requête SQL (fiches + métier + communes)
  DB-->>R: lignes
  R-->>S: List<Professional> (entités)
  S->>M: toSummaryDto(chaque entité)
  M-->>S: List<ProfessionalSummaryDto>
  Note over S: ferme la transaction
  S-->>C: DTO
  C-->>F: JSON (Jackson)
```

## 2. Démarrage de l'application

```mermaid
flowchart TD
  A["./mvnw compile"] --> B["javac : .java → .class dans target/classes<br/>Lombok ajoute getters et setters"]
  B --> C["DevTools voit target/classes changer → redémarre"]
  C --> D["Flyway : joue les migrations V* pas encore appliquées"]
  D --> E["Hibernate : compare chaque @Entity aux tables (validate)"]
  E -->|écart| X["Arrêt : Schema-validation error"]
  E -->|OK| F["Spring crée les beans (repositories, services, controllers)"]
  F --> G["Tomcat écoute sur le port 8080 : Started AnnuaireApiApplication"]
```

## 3. Build et outillage

**JVM (Java Virtual Machine)** — Programme qui exécute le bytecode Java (`.class`). Un seul processus permanent, qui garde les classes en mémoire. PHP, lui, repart de zéro à chaque requête.

**Bytecode** — Code compilé par `javac` à partir du `.java`. C'est lui qu'exécute la JVM, jamais le source.

**Maven** — Outil de build : télécharge les dépendances, compile, lance les tests, produit le `.jar`. Laravel : Composer + autoload.
Où : `annuaire-api/pom.xml`.

**Maven Wrapper (`mvnw`)** — Script qui télécharge la bonne version de Maven au premier lancement. Aucune installation globale.

**`pom.xml`** — Déclare dépendances, version de Java, plugins. Laravel : `composer.json`.

**Starter** — Dépendance Spring Boot qui en regroupe plusieurs cohérentes. `spring-boot-starter-data-jpa` apporte Hibernate, JPA et Spring Data. Voir : `./mvnw dependency:tree`.

**Lombok** — Bibliothèque branchée dans le compilateur : lit `@Getter`, `@Setter`, `@RequiredArgsConstructor` et ajoute les méthodes dans le `.class`. Le source n'en contient aucune. Preuve : `javap -p target/classes/.../Professional.class`.

**DevTools** — Redémarre l'application quand `target/classes` change. Ne recharge que ton code, pas les bibliothèques : environ 0,3 s. Désactivé en production.

**Docker Compose, volume, bind mount** — `compose.yaml` décrit les conteneurs `db` et `api`. Un *volume nommé* garde les données PostgreSQL entre deux lancements. Un *bind mount* (`./:/app`) donne au conteneur un accès direct au code de ton disque.

## 4. Base de données et migrations

**Flyway** — Applique les fichiers `V<n>__description.sql` dans l'ordre, **au démarrage de l'application**, et note chaque version dans `flyway_schema_history`. Laravel : `php artisan migrate` et la table `migrations`, mais déclenché automatiquement.
Où : `annuaire-api/src/main/resources/db/migration/`.

**Somme de contrôle (checksum)** — Empreinte de chaque migration appliquée. Modifier un fichier déjà joué bloque le démarrage. Toute évolution passe par une nouvelle version (ex. `V6__phone_e164.sql`).

```mermaid
flowchart LR
  V4["V4 : professional<br/>phone char(6)"] --> V5["V5 : 20 fiches<br/>271104"] --> V6["V6 : ALTER ... USING<br/>+687271104"]
```

**DDL transactionnel** — Sous PostgreSQL, `CREATE` et `ALTER` s'annulent par `ROLLBACK`. Permet de tester une migration sans rien laisser en base. Impossible sous MySQL.

**Collation `fr_ci_ai`** — Règle de comparaison du texte insensible à la casse et aux accents : `'medecin' = 'Médecin'`. Sert à l'unicité (`UNIQUE`) et à la recherche.

**Clé étrangère** — Colonne qui pointe vers l'`id` d'une autre table ; la base refuse une valeur inexistante. `professional.profession_id → profession.id`.

**Table de liaison** — Table qui ne contient que des paires d'identifiants, pour une relation plusieurs-à-plusieurs. `professional_city (professional_id, city_id)`. Laravel : table pivot.

**Contrainte `CHECK`** — Règle vérifiée par la base à chaque écriture : `CHECK (phone ~ '^\+687[0-9]{6}$')`.

**E.164** — Format international d'un numéro de téléphone : `+687271104`, sans espace. Stocké brut ; le front affiche `+687 27 11 04`.

## 5. Entités et ORM

**ORM (Object-Relational Mapping)** — Traduit objets ↔ lignes SQL. Laravel : Eloquent.

**JPA (Jakarta Persistence)** — Norme Java qui définit les annotations ORM (`@Entity`, `@Column`...). Imports `jakarta.persistence.*`.

**Hibernate** — Implémentation de JPA : c'est lui qui exécute le SQL. Le code importe la norme, pas Hibernate (sauf `@JdbcTypeCode`).

**Entité (`@Entity`)** — Classe liée à une table. Hibernate remplit ses champs par **réflexion** (accès direct aux champs privés), pas par les setters.

**`ddl-auto: validate`** — Hibernate vérifie au démarrage que chaque entité correspond à sa table, sans jamais la modifier. Flyway est seul propriétaire du schéma.

**`BaseEntity` / `@MappedSuperclass`** — Classe parente sans table ; ses champs (audit) sont recopiés dans chaque table fille. Laravel : un trait.

**Audit (`@CreatedDate`, `@LastModifiedDate`, `@CreatedBy`, `@LastModifiedBy`)** — Spring Data remplit ces champs avant chaque insertion ou mise à jour. Activé par `@EnableJpaAuditing` dans `config/JpaAuditingConfig.java`.

**Enum `@Enumerated(EnumType.STRING)`** — Stocke le nom de la constante (`'SUD'`), pas sa position : ajouter une valeur ne décale rien.

**Relations**

```mermaid
erDiagram
  PROFESSION ||--o{ PROFESSIONAL : "@ManyToOne"
  PROFESSIONAL }o--o{ CITY : "@ManyToMany via professional_city"
```

| Annotation | Lecture | Laravel |
|---|---|---|
| `@ManyToOne` + `@JoinColumn` | Plusieurs fiches pour un métier ; la clé étrangère est dans `professional` | `belongsTo` |
| `@ManyToMany` + `@JoinTable` | Une fiche dans plusieurs communes, une commune pour plusieurs fiches | `belongsToMany` |

**LAZY / EAGER** — LAZY : la relation n'est lue en base qu'au premier accès (`getCities()`). EAGER : lue tout de suite. Une relation LAZY lue hors transaction lève `LazyInitializationException`.

## 6. Accès aux données

**Repository (Spring Data)** — Interface sans code ; Spring génère l'implémentation au démarrage (`findAll`, `findById`, `save`, `delete`, `count`). Ne manipule que des entités.
Où : `repository/`.

**Méthode dérivée** — Requête déduite du nom de la méthode : `findByEmail(String email)`.

**Specification** — Requête construite en Java (API Criteria), un filtre ajouté seulement s'il est fourni. Laravel : `->when($x, fn($q) => ...)`.
Où : `repository/ProfessionalSpecifications.java`.

**Problème N+1 et `@EntityGraph`**

```mermaid
flowchart LR
  subgraph SANS["Sans @EntityGraph : 41 requêtes"]
    A1[1 requête : 20 fiches] --> A2[20 requêtes : métier de chaque fiche]
    A2 --> A3[20 requêtes : communes de chaque fiche]
  end
  subgraph AVEC["Avec @EntityGraph : 1 requête"]
    B1[fiches JOIN métier JOIN communes]
  end
```

Laravel : oublier `->with()` donne le même problème.

**`DISTINCT`** — Une fiche présente dans 3 communes du Sud sortirait 3 fois d'une jointure ; `query.distinct(true)` n'en garde qu'une.

## 7. Couches applicatives

**Controller (`@RestController`)** — Associe une URL à une méthode (`@GetMapping`), lit les paramètres (`@RequestParam`), renvoie un objet que Jackson convertit en JSON.

**DTO (Data Transfer Object)** — Objet de transport, sans logique ni lien avec la base. Forme exacte du JSON. N'envoie que le nécessaire (exigence de la consigne).

Pourquoi pas l'entité directement : elle exposerait l'audit et l'adresse, déclencherait des lectures LAZY hors transaction, et lierait le JSON au schéma de la base.

**Record** — Classe immuable déclarée en une ligne : `record CityDto(Long id, String name) {}`. Java génère constructeur, accesseurs, `equals`, `toString`.

**Mapper** — Seul endroit qui connaît l'entité et le DTO ; lit les getters, construit le record. Écrit à la main (pas de MapStruct).

**Jackson** — Bibliothèque JSON de Spring : objet Java ↔ JSON, un champ = une clé.

**Service (`@Service`)** — Logique métier. Ouvre la transaction, appelle repository et mapper.

**`@Valid @RequestBody`** — Spring lit le JSON du corps, remplit le record d'entrée, puis vérifie ses annotations (`@NotBlank`, `@Size`, `@Pattern`, `@Email`, `@NotEmpty`). Si une règle échoue, la méthode du controller n'est jamais appelée : réponse 400 directe. Laravel : Form Request.
Où : `dto/ProfessionalRequest.java`, `controller/ProfessionalController.java`.

**ProblemDetail (RFC 9457)** — Format normalisé des erreurs HTTP (`application/problem+json`) : `type`, `title`, `status`, `detail`, `instance`. Nous y ajoutons `errors` : un message par champ, affiché par le front sous chaque champ du formulaire.

```json
{ "title": "Données invalides", "status": 400, "detail": "Un ou plusieurs champs sont invalides.",
  "errors": { "email": "L'email n'est pas valide." } }
```

**`@RestControllerAdvice`** — Classe qui intercepte les exceptions de tous les controllers et les traduit en réponses HTTP. Laravel : `app/Exceptions/Handler.php` (`render`).
Où : `exception/GlobalExceptionHandler.java`.

```mermaid
flowchart LR
  E1["Règle @Valid non respectée"] --> H[GlobalExceptionHandler]
  E2["InvalidReferenceException<br/>métier ou commune inconnus"] --> H
  E3["ResourceNotFoundException"] --> H
  E4["DuplicateEmailException"] --> H
  E5["Paramètre ou JSON illisible"] --> H
  H -->|400| R1[ProblemDetail]
  H -->|404| R1
  H -->|409| R1
```

| Code | Cas |
|---|---|
| 400 | Champ invalide, métier ou commune inconnus, paramètre d'URL invalide, JSON illisible |
| 404 | Fiche inconnue |
| 409 | Email déjà utilisé par une autre fiche |

## 8. Spring : injection et transactions

**Bean** — Objet créé et géré par Spring (repositories, services, controllers, mappers). Laravel : un service du conteneur.

**`@Component`, `@Service`, `@RestController`** — Déclarent une classe comme bean.

**Injection de dépendances** — Spring fournit lui-même les objets dont une classe a besoin, via son constructeur. `@RequiredArgsConstructor` (Lombok) génère ce constructeur à partir des champs `final`. Laravel : injection par constructeur.

```mermaid
flowchart LR
  Spring((Spring)) -->|injecte| C[ProfessionalController]
  Spring -->|injecte| S[ProfessionalService]
  Spring -->|injecte| R[ProfessionalRepository]
  Spring -->|injecte| M[ProfessionalMapper]
  C -->|utilise| S
  S -->|utilise| R
  S -->|utilise| M
```

**Transaction (`@Transactional`)** — Ensemble d'opérations SQL validées ou annulées ensemble. `readOnly = true` pour une lecture. Laravel : `DB::transaction()`.

**`save` / `saveAndFlush`** — `save` confie l'entité à Hibernate, qui n'écrit en base qu'à la fin de la transaction. `saveAndFlush` écrit tout de suite. Utilisé à la création et à la modification : l'audit (`updatedAt`) est rempli au moment de l'écriture, il doit l'être avant la construction du DTO de réponse.

**Collection modifiée sans `UPDATE` (`markAsModified`)** — Si seules les communes d'une fiche changent, Hibernate écrit la table de liaison mais pas la ligne `professional` : l'audit ne se déclenche pas. `BaseEntity.markAsModified()` rend l'entité « sale », Hibernate envoie alors l'`UPDATE` et l'audit met à jour `updatedAt` et `updatedBy`.

**`open-in-view: false`** — La session Hibernate se ferme à la fin du service. Conséquence : la conversion entité → DTO se fait dans le service, sinon les relations LAZY ne sont plus lisibles.
