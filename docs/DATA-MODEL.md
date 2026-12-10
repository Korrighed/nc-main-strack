# Modèle de données logique — Annuaire des professionnels

Statut : validé (2026-12-06), révisé (2026-12-08 : communes d'exercice multiples)
Couvre : consigne du recruteur (`README.md` § « Consigne du recruteur »). Remplace l'esquisse `README.md` § 5.

Ce document fixe les tables, champs, types et règles **avant** d'écrire entités et migrations.
Les entités JPA et les migrations Flyway en découlent. En cas d'écart, ce document fait foi.

## 1. Décisions prises

| Date | Décision | Alternative écartée | Raison |
|---|---|---|---|
| 2026-12-06 | Deux tables distinctes : `professional` (fiche d'annuaire) et `app_user` (compte de connexion) | Une seule table `app_user` mêlant fiche et compte | Une fiche se crée sans compte. Un compte a toujours login et mot de passe. Un admin n'a pas de fiche. Chaque table garde des règles simples |
| 2026-12-06 | Un compte `PROFESSIONAL` est lié à exactement une fiche ; une fiche a au plus un compte (un-à-un facultatif) | Plusieurs comptes par fiche | Un professionnel gère sa propre fiche |
| 2026-12-06 | Deux rôles : `ADMIN` et `PROFESSIONAL`, enum `UserRole` sur `app_user` | Pas de rôle | Il existe des comptes administrateurs |
| 2026-12-06 | Table de référence `profession` : liste plate des métiers | Liste hiérarchique (Santé > Kinésithérapeute) | Pas de besoin de sous-catégories. Un niveau suffit, extensible plus tard |
| 2026-12-06 | Communes en table de référence `city`, province en enum sur la commune | Enum des 33 communes ; table `province` | Ajout de commune envisagé plus tard (impossible sans recompiler avec un enum). Les 3 provinces sont figées |
| 2026-12-06 | Métier et commune obligatoires sur une fiche ; adresse facultative | Commune facultative | Consigne : « surtout type d'activité et la ville ». La recherche repose dessus |
| 2026-12-06 | Libellés, noms de commune, emails et logins uniques sans tenir compte de la casse ni des accents | Unicité stricte (`Médecin` ≠ `medecin`) | Éviter les doublons de saisie |
| 2026-12-06 | Les 4 champs d'audit sur toutes les tables, remplis automatiquement. `created_by` / `updated_by` = `system` tant que la connexion n'existe pas, puis le `login` connecté | Dates seules (comme `timestamps()` de Laravel) | Exigence explicite de la consigne |
| 2026-12-06 | ~~Téléphone stocké sur 6 chiffres exactement, sans indicatif~~ Remplacée le 2026-12-08 | Format international stocké | Application calédonienne : numéro local uniquement |
| 2026-12-06 | Authentification par une bibliothèque, implémentée plus tard dans le plan | Authentification maison | Sécurité : ne pas réinventer le hachage ni les sessions |
| 2026-12-06 | Un code postal par commune | Table des codes postaux | Confirmé par la source officielle : un seul code par commune (§ 10) |
| 2026-12-06 | Une fiche peut être désactivée (enum `ProfessionalStatus`) ou supprimée définitivement | Suppression seule ; désactivation seule | Désactiver garde l'historique ; supprimer corrige une erreur de saisie |
| 2026-12-06 | Suppression d'une fiche refusée si un compte y est lié : on la désactive à la place | Suppression en cascade du compte | Ne jamais supprimer un compte par effet de bord |
| 2026-12-06 | Communes extraites une fois de l'API data.gouv.nc vers la migration `V2` | Appel de l'API à l'exécution | Le projet doit démarrer hors ligne, à l'identique chez le recruteur |
| 2026-12-06 | Poya, à cheval sur deux provinces, devient deux lignes : `Poya Nord` (`NORD`) et `Poya Sud` (`SUD`), même code INSEE et même code postal | Une seule ligne rattachée à une province ; table de liaison commune ↔ province | Chaque fiche est localisée du bon côté. Une recherche par province reste exacte |
| 2026-12-08 | ~~Téléphone calédonien seul~~ Élargi le 2026-12-10. Téléphone stocké brut au format E.164 : `+687` puis 6 chiffres, sans espace (`+687271104`). Le front ajoute `+687` à la saisie ; l'API valide strictement. Migration `V6`, qui convertit les fiches existantes | 6 chiffres sans indicatif ; normalisation par un service du back | Donnée brute autonome, utilisable telle quelle (lien `tel:`, SMS, export). Le front est la seule source de saisie : normaliser côté back est un bonus |
| 2026-12-10 | Téléphone international accepté : E.164 général, `+` puis 7 à 15 chiffres, le premier différent de 0 (`varchar(16)`). Le front pré-remplit `+687`, modifiable. Migration `V7` | Calédonien seul (`+687` + 6 chiffres) | Professionnels joignables depuis l'étranger. 15 chiffres : maximum de la norme E.164 ; 7 : minimum choisi par nous, aucune norme ne le fixe |
| 2026-12-08 | Nom et prénom en `varchar(255)`, sans restriction de caractères (seul le vide est refusé) | 35 (référence britannique), 64, 100 | Aucune norme. Ne pas refuser de vrais noms longs ou composés (W3C) |
| 2026-12-08 | Mot de passe : comportement par défaut de BCrypt et de Spring Security, sans règle maison | Règle de longueur NIST appliquée à la main | Ne pas réinventer ce que la bibliothèque gère |
| 2026-12-08 | Même taille maximale en base, dans la validation du back et dans le formulaire front (RI-15) | Tailles libres par couche | Une saisie acceptée par le front ne doit jamais être rejetée par la base |
| 2026-12-08 | Communes et métiers en deux migrations distinctes (`V2`, `V3`) | Une seule migration de référentiels | Une source par fichier : la mention de licence ne couvre que les communes ; chaque liste se corrige séparément |
| 2026-12-06 | Noms à article réécrits : `L'Île-des-Pins`, `Le Mont-Dore` | Format de la source (`Île-des-Pins (L')`) | Plus naturel à l'affichage |
| 2026-12-08 | Une fiche exerce dans **une ou plusieurs** communes : relation plusieurs-à-plusieurs par la table de liaison `professional_city`. Remplace `professional.city_id` | Commune principale (`city_id`) + zones d'intervention séparées | Professionnels nomades (plusieurs communes). Une seule notion de commune : recherche simple |
| 2026-12-08 | Table de liaison sans entité ni champs d'audit (`@ManyToMany` simple) | Entité `ProfessionalCity` avec audit | La consigne exige l'audit sur les entités ; la liaison n'en est pas une. L'audit de la fiche suffit |
| 2026-12-08 | « Au moins une commune par fiche » vérifié par l'API, pas par la base | Contrainte SQL | Une contrainte SQL porte sur une ligne ; elle ne peut pas exiger l'existence de lignes dans une autre table sans trigger |

## 2. Vue d'ensemble

```mermaid
erDiagram
  PROFESSION ||--o{ PROFESSIONAL : "exercée par"
  PROFESSIONAL ||--|{ PROFESSIONAL_CITY : "exerce dans"
  CITY ||--o{ PROFESSIONAL_CITY : "accueille"
  PROFESSIONAL |o--o| APP_USER : "gérée par"
  PROFESSION {
    bigint id PK
    varchar label UK "Médecin, Coiffeur..."
  }
  CITY {
    bigint id PK
    varchar name UK "Nouméa, Koumac..."
    char insee_code "98818, UK avec province"
    char postal_code "98800"
    varchar province "enum Province"
  }
  PROFESSIONAL {
    bigint id PK
    varchar last_name
    varchar first_name
    varchar phone "E.164 : +687271104"
    varchar email UK
    varchar address "facultatif"
    varchar status "enum ProfessionalStatus"
    bigint profession_id FK
  }
  PROFESSIONAL_CITY {
    bigint professional_id PK, FK
    bigint city_id PK, FK
  }
  APP_USER {
    bigint id PK
    varchar login UK
    varchar password_hash
    varchar role "enum UserRole"
    bigint professional_id FK "UK, facultatif"
  }
```

Lecture des cardinalités :

| Relation | Lecture | JPA | Eloquent |
|---|---|---|---|
| `PROFESSION` → `PROFESSIONAL` | Une fiche a **un** métier. Un métier est partagé par **zéro ou plusieurs** fiches | `@ManyToOne` sur `Professional` | `belongsTo` |
| `PROFESSIONAL` ↔ `CITY` | Une fiche exerce dans **une ou plusieurs** communes. Une commune accueille **zéro ou plusieurs** fiches. La table `PROFESSIONAL_CITY` stocke les paires | `@ManyToMany` + `@JoinTable` sur `Professional` | `belongsToMany` (table pivot) |
| `PROFESSIONAL` ↔ `APP_USER` | Une fiche a **zéro ou un** compte. Un compte a **zéro ou une** fiche | `@OneToOne` sur `AppUser` | `belongsTo` + `hasOne` |

La « région » de la consigne = la province de la commune.
Champs d'audit omis du diagramme pour la lisibilité. Ils sont présents dans toutes les tables (§ 4), sauf la table de liaison `professional_city`.

### Fiche et compte : qui a quoi

```mermaid
flowchart LR
  subgraph FICHES["PROFESSIONAL : fiches d'annuaire"]
    F1[Marie, médecin]
    F2[Paul, coiffeur]
  end
  subgraph COMPTES["APP_USER : comptes de connexion"]
    A1["admin1 (ADMIN)"]
    A2["mwamytan (PROFESSIONAL)"]
  end
  A2 --> F1
```

- Marie a une fiche et un compte : elle pourra modifier sa fiche elle-même.
- Paul a une fiche sans compte : créée par un admin, visible dans l'annuaire.
- `admin1` a un compte sans fiche : il administre, il n'apparaît pas dans l'annuaire.

### Où placer la clé de la relation un-à-un

La clé étrangère `professional_id` est dans `app_user`, avec une contrainte `UNIQUE` :

- `UNIQUE` empêche deux comptes de pointer la même fiche : c'est ce qui rend la relation un-à-un.
- Placée côté compte, elle reste vide pour un `ADMIN`, sans colonne inutile côté fiche.
- La fiche existe d'abord, le compte vient ensuite : on crée un professionnel avant de lui ouvrir un accès.

## 3. Deux familles de tables

```mermaid
flowchart LR
  subgraph REF["Référentiels : remplis par Flyway, lecture seule dans l'interface"]
    P[PROFESSION]
    C[CITY]
  end
  subgraph METIER["Données métier : créées et modifiées depuis l'interface"]
    F[PROFESSIONAL]
    L[PROFESSIONAL_CITY]
    U[APP_USER]
  end
  P --> F
  F --> L
  C --> L
  U --> F
```

- **Référentiels** : listes fermées alimentant les filtres de recherche et les listes déroulantes du formulaire. Équivalent Laravel : tables remplies par un seeder.
- **Données métier** : ce que l'interface crée, modifie et supprime.

## 4. Champs d'audit communs

Exigence de la consigne : « date de création, date de mise à jour, l'utilisateur de création et l'utilisateur de mise à jour ».

| Champ | Type SQL | Obligatoire | Règle | Exemple |
|---|---|---|---|---|
| `created_at` | `timestamptz` | oui | Rempli à l'insertion, jamais modifié ensuite | `2026-12-06 10:15:00+11` |
| `updated_at` | `timestamptz` | oui | Rempli à l'insertion, mis à jour à chaque modification | `2026-12-07 08:00:00+11` |
| `created_by` | `varchar(100)` | oui | Rempli à l'insertion, jamais modifié ensuite | `system` |
| `updated_by` | `varchar(100)` | oui | Mis à jour à chaque modification | `admin1` |

- `timestamptz` (*timestamp with time zone*) : PostgreSQL stocke l'instant en UTC et le convertit à l'affichage. Évite les ambiguïtés de fuseau (Nouméa = UTC+11).
- `created_by` / `updated_by` : `system` tant que la connexion n'existe pas, puis le `login` du compte connecté.
- Laravel : `timestamps()` ne fournit que les deux dates. Les deux auteurs demandent un package tiers. Spring Data JPA gère les quatre (*auditing*).

Factorisation côté Java : une classe parente commune aux entités. Elle ne correspond à aucune table ; ses champs sont recopiés dans chaque table fille.

```mermaid
classDiagram
  class BaseEntity {
    <<abstract>>
    createdAt
    updatedAt
    createdBy
    updatedBy
  }
  BaseEntity <|-- Profession
  BaseEntity <|-- City
  BaseEntity <|-- Professional
  BaseEntity <|-- AppUser
```

Équivalent Laravel : `$table->timestamps()` dans la migration + un trait partagé par les modèles.

## 5. Entités

### PROFESSION

Stockage : base PostgreSQL, table `profession`. Référentiel.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire, générée par la base | `1` |
| `label` | `varchar(100)` collation `fr_ci_ai` | oui | Unique, insensible à la casse et aux accents (§ 7) | `Médecin généraliste` |

### CITY

Stockage : base PostgreSQL, table `city`. Référentiel : les 33 communes de Nouvelle-Calédonie, soit 34 lignes (Poya en deux parties).

Une ligne de `city` est une **commune dans une province**. Pour 32 communes, c'est la commune entière. Poya, coupée par la limite Nord / Sud, donne deux lignes.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire | `1` |
| `name` | `varchar(100)` collation `fr_ci_ai` | oui | Unique. Nom avec accents (`nom_minus` de la source) | `Koumac` |
| `insee_code` | `char(5)` | oui | Code officiel de la commune (`code_com`), stable : sert de clé pour resynchroniser avec la source. Unique **avec** `province` (Poya : même code, deux provinces) | `98812` |
| `postal_code` | `char(5)` | oui | 5 chiffres, commence par `988` (`code_post`) | `98850` |
| `province` | `varchar(20)` | oui | Valeur de l'enum `Province` | `NORD` |

### PROFESSIONAL

Stockage : base PostgreSQL, table `professional`. Donnée métier : la fiche d'annuaire.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire | `42` |
| `last_name` | `varchar(255)` | oui | Non vide. Tous caractères acceptés | `Wamytan` |
| `first_name` | `varchar(255)` | oui | Non vide. Tous caractères acceptés | `Rose-Marie` |
| `phone` | `varchar(16)` | oui | Un seul numéro. Format E.164 : `+`, indicatif pays, numéro, sans espace (7 à 15 chiffres). Le front pré-remplit `+687` et affiche `+687 27 11 04` | `+687271104` |
| `email` | `varchar(254)` collation `fr_ci_ai` | oui | Un seul email. Format valide, unique | `m.wamytan@exemple.nc` |
| `address` | `varchar(255)` | non | Rue et numéro, texte libre. Les communes d'exercice sont dans `professional_city` | `12 rue de l'Alma` |
| `status` | `varchar(20)` | oui | Valeur de l'enum `ProfessionalStatus`. Défaut `ACTIVE` | `ACTIVE` |
| `profession_id` | `bigint` | oui | Clé étrangère → `profession.id` | `1` |

Tailles retenues et leur fondement :

| Champ | Taille | Fondement |
|---|---|---|
| `email` | 254 | Longueur maximale d'une adresse : RFC 3696, erratum 1690 (https://errata.rfc-editor.org/eid1690) |
| `phone` | 16 | `+` + 15 chiffres au plus : maximum de la norme E.164 (UIT). Un numéro calédonien en utilise 9 (`+687` + 6 chiffres, plan fermé déposé à l'UIT par l'OPT) |
| `last_name`, `first_name` | 255 | Aucune norme. Le W3C recommande de ne pas limiter la taille des noms (https://www.w3.org/International/questions/qa-personal-names) |
| `address` | 255 | Aucune norme confirmée ; une seule ligne libre |

### PROFESSIONAL_CITY

Stockage : base PostgreSQL, table `professional_city`. Table de liaison : une ligne = « telle fiche exerce dans telle commune ».

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `professional_id` | `bigint` | oui | Clé étrangère → `professional.id`. Suppression de la fiche = suppression de ses lignes (`ON DELETE CASCADE`) | `42` |
| `city_id` | `bigint` | oui | Clé étrangère → `city.id`. Pas de cascade : une commune utilisée ne se supprime pas | `5` |

- Clé primaire composite `(professional_id, city_id)` : une même commune ne peut pas être liée deux fois à la même fiche.
- Pas d'entité Java ni de champs d'audit : JPA la gère seule via `@ManyToMany` + `@JoinTable` sur `Professional`. Équivalent Laravel : table pivot de `belongsToMany`, sans modèle.
- Exemple : un kinésithérapeute à Nouméa et au Mont-Dore = deux lignes `(42, Nouméa)`, `(42, Le Mont-Dore)`.

### APP_USER

Stockage : base PostgreSQL, table `app_user`. Donnée métier : le compte de connexion.
Nom `app_user` et non `user` : `user` est un mot réservé de PostgreSQL.

| Champ | Type SQL | Obligatoire | Contrainte / règle | Exemple |
|---|---|---|---|---|
| `id` | `bigint` identité | oui | Clé primaire | `7` |
| `login` | `varchar(50)` collation `fr_ci_ai` | oui | Unique | `mwamytan` |
| `password_hash` | `varchar(100)` | oui | Empreinte BCrypt, jamais le mot de passe en clair | `$2a$10$...` |
| `role` | `varchar(20)` | oui | Valeur de l'enum `UserRole` | `PROFESSIONAL` |
| `professional_id` | `bigint` | selon le rôle | Clé étrangère → `professional.id`, unique. Obligatoire si `PROFESSIONAL`, vide si `ADMIN` | `42` |

`varchar(100)` pour `password_hash` : une empreinte BCrypt fait 60 caractères ; la marge couvre un changement d'algorithme. Règles de saisie du mot de passe : celles de BCrypt et de Spring Security par défaut.

## 6. Enums

Stockés en texte (nom de la constante), jamais par position : ajouter une valeur ne décale pas les données existantes.

| Enum | Valeurs | Utilisé par |
|---|---|---|
| `Province` | `SUD`, `NORD`, `ILES_LOYAUTE` | `city.province` |
| `UserRole` | `ADMIN`, `PROFESSIONAL` | `app_user.role` |
| `ProfessionalStatus` | `ACTIVE`, `INACTIVE` | `professional.status` |

Cycle de vie d'une fiche :

```mermaid
stateDiagram-v2
  [*] --> ACTIVE : création par un ADMIN
  ACTIVE --> INACTIVE : désactivation
  INACTIVE --> ACTIVE : réactivation
  ACTIVE --> [*] : suppression (aucun compte lié)
  INACTIVE --> [*] : suppression (aucun compte lié)
```

- `INACTIVE` : la fiche reste en base, masquée de la recherche publique.
- Suppression : définitive, réservée aux `ADMIN`, refusée si un compte est lié à la fiche. Dans ce cas, on désactive.

Droits prévus par rôle (appliqués quand l'authentification sera en place) :

| Action | Visiteur | `PROFESSIONAL` | `ADMIN` |
|---|---|---|---|
| Rechercher, consulter les fiches | oui | oui | oui |
| Modifier une fiche | non | la sienne | toutes |
| Créer une fiche | non | non | oui |
| Désactiver / réactiver une fiche | non | non | oui |
| Supprimer une fiche | non | non | oui, si aucun compte lié |
| Gérer les comptes | non | non | oui |

## 7. Texte en français : accents, casse, doublons

| Problème | Exemple | Réponse | Où |
|---|---|---|---|
| Stocker les accents sans les abîmer | `Médecin` devient `MÃ©decin` | Encodage UTF-8 de bout en bout. Base déjà en `UTF8` (vérifié) | Base, API (JSON), front |
| Empêcher les doublons de saisie | `Médecin`, `medecin`, `MÉDECIN` | Collation `fr_ci_ai` sur la colonne + contrainte `UNIQUE` | Migration |
| Trouver sans taper les accents | Saisir `medecin` trouve `Médecin` | Même collation : la comparaison ignore casse et accents | Requêtes de recherche |

**Collation** : règle de comparaison et de tri du texte. PostgreSQL permet d'en déclarer une « insensible à la casse et aux accents » (*case-insensitive, accent-insensitive*, d'où `ci_ai`), fournie par la bibliothèque ICU :

```sql
CREATE COLLATION fr_ci_ai (provider = icu, locale = 'fr-u-ks-level1', deterministic = false);
```

Vérifié le 2026-12-06 sur le conteneur `postgres:18` (test annulé, rien de créé) :

- `'medecin' = 'Médecin'` → vrai ;
- `LIKE 'MEDE%'` trouve `Médecin` (pris en charge depuis PostgreSQL 18) ;
- insérer `MEDECIN` après `Médecin` → refusé par la contrainte `UNIQUE`.

**Pourquoi pas seulement côté Java** : une annotation sur l'entité (`@Column(unique = true)`) ne crée rien en base avec `ddl-auto: validate`, et ignorerait de toute façon casse et accents. La règle doit vivre dans le schéma, donc dans la migration Flyway. Côté Java, on normalise la saisie (espaces superflus retirés) et on traduit l'erreur de doublon en message lisible.

## 8. Recherche

Exigence : rechercher par métier et par région ou commune. Afficher nom, prénom, téléphone, email.

```mermaid
flowchart LR
  F1["Filtre métier (optionnel)"] --> Q[Requête]
  F2["Filtre commune (optionnel)"] --> Q
  F3["Filtre province (optionnel)"] --> Q
  Q --> J["professional JOIN profession JOIN professional_city JOIN city"]
  J --> D["DISTINCT : une ligne par fiche"]
  D --> R["Résultats : nom, prénom, téléphone, email, métier, communes"]
```

- La recherche ne lit que les fiches. `app_user` n'intervient pas : un admin n'apparaît jamais.
- Seules les fiches `status = 'ACTIVE'` apparaissent dans la recherche publique.
- Les filtres se combinent (ET logique). Aucun filtre = toutes les fiches.
- Filtre commune : fiches qui exercent **au moins** dans cette commune.
- Le filtre province passe par les communes : fiches qui exercent dans au moins une commune de cette province.
- `DISTINCT` obligatoire : sans lui, une fiche présente dans 3 communes du Sud sort 3 fois pour « province Sud ».
- Filtre commune « Poya » : propose `Poya Nord` et `Poya Sud` séparément dans la liste ; regrouper par `insee_code` si un filtre « toute la commune » est voulu plus tard.
- Rien de `app_user` (login, empreinte) n'est jamais renvoyé par la recherche.

## 9. Règles d'intégrité

| ID | Règle | Où elle est appliquée |
|---|---|---|
| RI-01 | Libellé de métier, nom de commune, email de fiche, login : uniques sans tenir compte de la casse ni des accents | Collation `fr_ci_ai` + `UNIQUE` (migration) + message clair renvoyé au front |
| RI-02 | Une fiche référence un métier existant ; chaque commune liée existe | Clés étrangères `NOT NULL` (migration) |
| RI-03 | Un métier ou une commune utilisés ne peuvent pas être supprimés | Clés étrangères sans `ON DELETE CASCADE` (migration) |
| RI-04 | Une fiche a au plus un compte | `UNIQUE` sur `app_user.professional_id` (migration) |
| RI-05 | Un compte `PROFESSIONAL` a une fiche ; un compte `ADMIN` n'en a pas | `CHECK ((role = 'PROFESSIONAL') = (professional_id IS NOT NULL))` (migration) + validation (service) |
| RI-06 | Champs obligatoires non vides, email au format valide | Validation des DTO entrants (API) + `NOT NULL` (migration) |
| RI-07 | Province et rôle stockés appartiennent à leur enum | `@Enumerated(EnumType.STRING)` (entité) + contrainte `CHECK` (migration) |
| RI-08 | Le téléphone est au format E.164 : `+` puis 7 à 15 chiffres, le premier différent de 0 | Validation du DTO `@Pattern(regexp = "^\\+[1-9][0-9]{6,14}$")` (API) + `CHECK (phone ~ '^\+[1-9][0-9]{6,14}$')` (migration). Le front pré-remplit `+687` et retire les espaces avant envoi |
| RI-09 | `created_at` et `created_by` ne changent jamais après insertion | Auditing JPA, colonnes non modifiables (entité) |
| RI-10 | Le mot de passe n'est jamais stocké ni renvoyé en clair | Hachage BCrypt avant enregistrement (service) ; absent des DTO de sortie |
| RI-11 | Une fiche liée à un compte ne peut pas être supprimée | Clé étrangère `app_user.professional_id` sans `ON DELETE CASCADE` (migration) + message « désactivez la fiche » (service) |
| RI-12 | Un couple (code INSEE, province) est unique | `UNIQUE (insee_code, province)` (migration) |
| RI-13 | Une fiche exerce dans au moins une commune | Validation du DTO entrant (`@NotEmpty` sur la liste des communes, API). Non garanti par la base |
| RI-14 | Une commune n'est liée qu'une fois à une même fiche | Clé primaire composite `(professional_id, city_id)` (migration) |
| RI-15 | Une même taille maximale par champ dans toutes les couches | Colonne (migration) = `@Size(max = …)` (DTO) = `maxlength` (formulaire Angular) |

Double protection volontaire : la validation API donne un message lisible ; la contrainte SQL garantit la règle même si une donnée arrive par un autre chemin.

## 10. Persistance et migrations

| Migration | Contenu | Étape du plan |
|---|---|---|
| `V1__create_reference_tables.sql` | Collation `fr_ci_ai`, tables `profession`, `city` | 2 |
| `V2__insert_cities.sql` | 34 lignes de communes (source ci-dessous, citée en tête du fichier) | 3 |
| `V3__insert_professions.sql` | Liste des métiers | 3 |
| `V4__create_professional.sql` | Tables `professional` et `professional_city`, clés étrangères | 4 |
| `V5__insert_professional_samples.sql` | Fiches de démonstration, téléphones sur 6 chiffres | 4 |
| `V6__phone_e164.sql` | Téléphone au format E.164 (`char(10)`, nouveau `CHECK`) ; convertit les fiches de `V5` | 4 |
| `V7__phone_international.sql` | Téléphone E.164 général (`varchar(16)`, nouveau `CHECK`) ; les fiches existantes restent valides | 6 |
| `V8__create_app_user.sql` | Table `app_user` | Étape authentification (à placer dans le plan) |

- Le schéma appartient à Flyway. Hibernate se contente de le vérifier au démarrage (`ddl-auto: validate`).
- Une migration appliquée n'est jamais modifiée : toute évolution = nouvelle migration.
- `app_user` arrive avec l'authentification : inutile de la créer avant que la connexion existe.
- Volume attendu : 33 communes, une trentaine de métiers, quelques dizaines de fiches de démonstration.

### Source des communes

| Élément | Valeur |
|---|---|
| Jeu de données | *Communes de la Nouvelle-Calédonie*, Gouvernement de la Nouvelle-Calédonie |
| Page | https://data.gouv.nc/explore/dataset/communes-nc/information/ |
| API | `https://data.gouv.nc/api/explore/v2.1/catalog/datasets/communes-nc/records?limit=100` |
| Licence | Licence Ouverte v2.0 (Etalab) : réutilisation libre avec mention de la source |
| Producteur | Gouvernement de la Nouvelle-Calédonie |
| Dernière mise à jour des données | 2020-07-29 (métadonnées de l'API) |
| Contenu vérifié le 2026-12-06, extrait le 2026-12-08 | 33 communes, un code postal chacune, champs `nom_commune`, `nom_minus`, `code_com`, `code_post`, `province` |

Correspondance avec la table `city` :

| Source | Colonne | Transformation |
|---|---|---|
| `nom_minus` | `name` | Aucune, sauf `Île-des-Pins (L')` → `L'Île-des-Pins`, `Mont-Dore (Le)` → `Le Mont-Dore`, `Poya` → `Poya Nord` et `Poya Sud` |
| `code_com` | `insee_code` | Aucune |
| `code_post` | `postal_code` | Aucune |
| `province` | `province` | `province Sud` → `SUD`, `province Nord` → `NORD`, `province des îles Loyauté` → `ILES_LOYAUTE`. Poya : une ligne par province |

Extraction : l'API est appelée **une fois**, à l'écriture de `V2`. La licence impose de citer le producteur et la date de mise à jour : mention en tête de `V2` et dans le README (§ « Sources des données »). Le résultat est figé en SQL dans la migration. L'application n'appelle jamais l'API à l'exécution.

```mermaid
flowchart LR
  A["API data.gouv.nc"] -->|"extraction unique (curl)"| B["V2__insert_cities.sql"]
  B -->|"Flyway au démarrage"| C[(table city)]
  D[Application] --> C
```

## 11. Questions ouvertes

Aucune. Toutes les questions ont été tranchées (§ 1).
