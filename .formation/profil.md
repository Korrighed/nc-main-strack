# Profil apprenant

Maintenu par l'agent `formateur`. Modifiable à la main.

## Étape en cours

Étape 2 — enums, `BaseEntity`, entités `Profession` et `City`, migration V1 (voir `docs/DATA-MODEL.md` et `README.md` § « Plan de réalisation »).

## Objectif

Être capable de construire et d'expliquer seul une application Spring Boot + Angular + PostgreSQL, et de la défendre face à un recruteur.

## Acquis

- PHP, Laravel (MVC, Eloquent, migrations, Form Requests, API Resources).
- Développement web général (HTTP, JSON, SQL, git).
- Docker (installé, usage de base à confirmer).
- 2026-12-06 : réflexe `cp .env.example .env` face à l'erreur d'interpolation de compose.
- 2026-12-06 : lecture des tags Docker (version, OS de base, ex. `18`, `18-alpine`).

## Fragile

- 2026-12-06 : chaîne `.env` → compose → `environment:` → conteneur. Croit que le conteneur lit `.env` directement.
- 2026-12-06 : lancer `docker compose` depuis le bon dossier et depuis le terminal WSL (pas MSYS2).
- 2026-12-06 : rôle de chaque outil au démarrage (Maven compile, Flyway migre, Hibernate valide). Croyait que Maven génère les entités depuis les tables.
- 2026-12-06 : rôle des dépendances `postgresql` (pilote JDBC, pas ORM), `lombok` (génération de code, pas documentation), `devtools` (redémarrage auto, pas compilation).

## Idées fausses corrigées

- 2026-12-06 : Quarkus est un outil Docker → c'est un framework Java concurrent de Spring Boot. Ses Dev Services lancent les conteneurs de dev ; équivalent Spring : `spring-boot-docker-compose`.
- 2026-12-06 : `latest` est juste moins stable → surtout un saut silencieux de version majeure, incompatible avec le volume de données existant.
- 2026-12-06 : redémarrer le conteneur applique le correctif mineur → il faut `docker compose pull` puis `docker compose up -d`.
- 2026-12-06 : `down`/`up` (réponse incomplète) → les données survivent grâce au volume nommé, sauf avec `down -v`.

## Notes de calibrage

- 2026-12-06 : aucune connaissance Java, Spring, Maven, Angular déclarée.
- 2026-12-06 : préfère un rythme rapide et un setup cohérent (100 % Docker) aux raccourcis mixtes.
- 2026-12-06 : exige un document de conception (Markdown + Mermaid) validé avant tout code structurel.
- 2026-12-06 : délègue les opérations de mise en place (déplacements, git, docker) à l'agent ; garde la main sur les commandes de génération et de build.
