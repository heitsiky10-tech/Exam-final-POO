# BankApi

API bancaire Spring Boot (comptes + transactions), en JDBC brut (sans JPA/Hibernate).

## Ce qui a été corrigé par rapport au zip original

Le zip contenait uniquement des fichiers `.java` en vrac, sans projet Maven autour.
Un projet Spring Boot a besoin de :

- un `pom.xml` déclarant Spring Boot, le driver PostgreSQL, Lombok, etc.
- l'arborescence standard `src/main/java/...` / `src/main/resources/...`
- un fichier de configuration (`application.yaml`) qui branche le `DataSource`
  utilisé par `DatabaseConnection`

C'est ce qui a été reconstruit ici. Le code métier (models, repositories,
services, controllers) n'a pas été modifié.

## Prérequis

- Java 17+
- Maven 3.9+
- PostgreSQL en local (ou accessible)

## Configuration

1. Copie `.env.example` en `.env` et adapte les valeurs à ta base :

   ```
   cp .env.example .env
   ```

2. Crée la base PostgreSQL si elle n'existe pas :

   ```
   createdb bankapi
   ```

3. Exécute le schéma manuellement (pas de JPA = pas de création auto des tables) :

   ```
   psql -d bankapi -f src/main/resources/schema.sql
   ```

## Lancer le projet

```
mvn spring-boot:run
```

L'API démarre par défaut sur `http://localhost:8080`.

## Endpoints disponibles

- `GET  /accounts/{id}/transactions` — transactions d'un compte (404 si compte inconnu)
- `GET  /accounts/{id}/balance` — solde calculé du compte (404 si compte inconnu)
- `GET  /transactions?type=in|out` — liste des transactions, filtrable par type
- `POST /transactions` — création d'une ou plusieurs transactions (body: liste de `Transaction`)

## Notes WSL / Windows

Si tu es sous WSL avec PostgreSQL installé côté Windows, utilise l'IP de l'hôte
Windows (pas `localhost`) dans `DB_HOST`, ou installe PostgreSQL directement
dans WSL pour éviter les soucis de réseau entre les deux environnements.
