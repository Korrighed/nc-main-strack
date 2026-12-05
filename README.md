# Annuaire de professionnels — Nouvelle-Calédonie

Application de recherche et de gestion de professionnels par type d'activité et par ville.
Exercice d'apprentissage proposé par un recruteur. Énoncé : [`consigne.md`](consigne.md).

## Stack

| Couche | Technologie |
|---|---|
| Back | Java, Spring Boot, Spring Data JPA / Hibernate, Lombok, Flyway, Maven |
| Front | Angular |
| Base de données | PostgreSQL (Docker) |
| IDE | IntelliJ IDEA Ultimate |

## Organisation du dépôt

| Chemin | Contenu |
|---|---|
| `consigne.md` | Énoncé du recruteur |
| `PLAN.md` | Plan de réalisation, choix techniques, étapes et points de contrôle |
| `backend/` | API Spring Boot *(à venir)* |
| `frontend/` | Application Angular *(à venir)* |
| `.claude/agents/formateur.md` | Agent Claude Code utilisé comme formateur |
| `.formation/` | Suivi d'apprentissage : profil, aide-mémoire des commandes, références, journal des séances |

## Démarche

Le projet sert à apprendre la stack en partant d'une expérience PHP/Laravel.
Je lance les commandes de génération, de build et de migration. Un agent IA écrit le code et l'explique, puis vérifie que je l'ai compris.
Le suivi de cette démarche est versionné dans `.formation/`.

Lancement de l'agent formateur depuis la racine du dépôt :

```bash
claude --agent formateur
```

## Lancement de l'application

*(À compléter à l'étape 10 du plan.)*
