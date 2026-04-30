# NeoBank — Domaine métier

Cœur métier d'une banque digitale personnelle, écrit en **Java 21 pur**, sans framework, sans base de données. Le projet est structuré pour démontrer une application rigoureuse des principes de **Clean Architecture** et de **Domain-Driven Design**.

Ce dépôt constitue la première phase d'un projet plus large — l'objectif final est une application Spring Boot complète avec API REST, persistance PostgreSQL, événements asynchrones et déploiement cloud. Cette phase se concentre exclusivement sur la modélisation du domaine et sa testabilité.

---

## Contexte du projet

NeoBank est une application de gestion de budget personnel orientée banque digitale. Le périmètre fonctionnel inclut :

- Gestion des utilisateurs avec parcours KYC (PENDING → ACTIVE → SUSPENDED)
- Comptes courants avec IBAN et solde
- Transactions (dépôt, retrait, transfert) avec cycle de vie strict
- Système de cashback configurable (taux fixe ou progressif, entre 1% et 5%)
- Wallet épargne alimenté automatiquement par le cashback

---

## Architecture

Le projet suit une **Clean Architecture en 4 couches**, où les dépendances pointent toujours vers l'intérieur. Le domaine ne connaît rien de l'infrastructure ni des frameworks.

```
┌────────────────────────────────────────────────┐
│  Infrastructure  (PostgreSQL, JPA, mailers)    │
│  ┌──────────────────────────────────────────┐  │
│  │  Application  (Use Cases, CQRS, DTOs)    │  │
│  │  ┌────────────────────────────────────┐  │  │
│  │  │  Domain  (Entités, règles, events) │  │  │
│  │  │                                    │  │  │
│  │  │  identity · account · transaction  │  │  │
│  │  │  cashback                          │  │  │
│  │  └────────────────────────────────────┘  │  │
│  └──────────────────────────────────────────┘  │
└────────────────────────────────────────────────┘
```

Cette phase implémente intégralement la couche **Domain**, partiellement la couche **Application**, et fournit une implémentation en mémoire de la couche **Infrastructure** pour les tests.

### Organisation par contexte métier (DDD)

Les packages suivent une organisation **fonctionnelle** plutôt que technique. Chaque sous-package du domaine correspond à un **bounded context** au sens DDD : un périmètre dans lequel un concept a un sens stable et non-ambigu.

```
src/main/java/com/neobank/
├── domain/
│   ├── identity/              ← gestion de l'identité (User, KYC, statut)
│   │   ├── User.java
│   │   ├── UserStatus.java
│   │   └── UserRepository.java
│   ├── transaction/           ← cycle de vie des transactions
│   │   ├── Transaction.java
│   │   ├── TransactionType.java
│   │   └── TransactionStatus.java
│   └── cashback/              ← politiques de cashback
│       ├── CashbackPolicy.java
│       ├── CashbackService.java
│       ├── FixedRateCashbackPolicy.java
│       └── ProgressiveRateCashbackPolicy.java
├── application/
│   ├── commands/              ← intentions d'écriture (CQRS)
│   │   ├── CreateUserCommand.java
│   │   ├── CreateUserHandler.java
│   │   └── WelcomeNotificationHandler.java
│   └── queries/               ← lectures optimisées (CQRS)
│       ├── TransactionQueryService.java
│       └── dto/
│           └── TransactionSummary.java
├── infrastructure/
│   └── persistence/
│       └── InMemoryUserRepository.java
└── shared/
    └── exception/
        └── UserNotFoundException.java
```

---

## Choix techniques et leur justification

### Java 21 (LTS)

Version Long Term Support la plus récente, supportée officiellement par Spring Boot 3.x. Elle apporte les Records, le pattern matching, les Sealed Classes — autant d'outils qui rendent le code de domaine plus expressif et plus sûr.

### Aucun framework dans le domaine

Les classes du package `domain/` ne portent aucune annotation Spring, JPA ou Jackson. Cela garantit que le domaine est :

- **Testable sans infrastructure** : les tests unitaires tournent en millisecondes, sans base de données ni contexte Spring.
- **Portable** : le domaine pourrait être réutilisé tel quel dans une CLI, un batch, ou une autre architecture (par exemple migrer vers Quarkus sans toucher au domaine).
- **Lisible** : aucune magie de framework ne masque la logique métier.

### `BigDecimal` pour tous les montants

`double` et `float` ont des erreurs d'arrondi inacceptables en finance. `BigDecimal` garantit la précision exacte et permet de spécifier explicitement la stratégie d'arrondi. Toutes les comparaisons utilisent `compareTo()` car `equals()` distingue `2.0` de `2.00`.

### Pattern Strategy pour le cashback

Le calcul du cashback est encapsulé derrière l'interface `CashbackPolicy`. Deux implémentations existent (`FixedRateCashbackPolicy`, `ProgressiveRateCashbackPolicy`) et toute nouvelle règle peut être ajoutée sans modifier le code existant — application directe du principe **Open/Closed** (le O de SOLID).

### Repository en interface dans le domaine

`UserRepository` est défini comme **interface dans le domaine**, pas dans l'infrastructure. C'est l'application du principe d'**inversion de dépendance** : le domaine définit le contrat, l'infrastructure l'implémente. Cela permet de fournir une implémentation `InMemoryUserRepository` pour les tests sans aucun couplage avec une technologie de persistance.

### Records pour les DTOs et Commands

Les classes immuables (DTOs de query, Commands CQRS) sont implémentées en `record` Java. Cela élimine le boilerplate (`equals`, `hashCode`, `toString`, getters générés automatiquement) et garantit l'immuabilité.

### Exceptions métier non-checkées

Les exceptions du domaine étendent `RuntimeException` plutôt que `Exception`. Cela évite de polluer chaque signature de méthode avec des `throws` et laisse la responsabilité de l'interception aux couches supérieures.

---

## Tests

La suite de tests utilise **JUnit 5**, **AssertJ** et **Mockito**. Elle est organisée par **scénario métier** grâce à `@Nested` et `@DisplayName`, ce qui rend les rapports de test directement lisibles comme une spécification.

```
src/test/java/com/neobank/
├── domain/
│   ├── identity/UserTest.java
│   ├── transaction/TransactionTest.java
│   └── cashback/CashbackPolicyTest.java
└── application/
    ├── commands/CreateUserHandlerTest.java
    └── queries/TransactionQueryServiceTest.java
```

Points notables :

- **Tests unitaires purs** sur le domaine, sans aucune dépendance externe.
- **Tests paramétrés** (`@ParameterizedTest` + `@CsvSource`) pour valider tous les paliers du cashback progressif en un seul test lisible.
- **Mockito** pour isoler les handlers applicatifs de leurs dépendances.
- **`ArgumentCaptor`** pour vérifier qu'un objet sauvegardé correspond exactement à la commande reçue.

---

## Lancer le projet

### Prérequis

- JDK 21 (Eclipse Temurin recommandé)
- Maven 3.9+ (ou utiliser le wrapper Maven d'IntelliJ)

### Compiler et tester

```bash
# Compiler
mvn clean compile

# Lancer la suite de tests
mvn test

# Compiler + tester + packager
mvn clean install
```

Les tests doivent tous passer en quelques secondes, sans configuration ni base de données.

---

## Suite du projet

Ce dépôt n'est que la première étape. Les phases suivantes prévues sont :

| Phase | Contenu |
|---|---|
| **1 — Domaine Java pur** | ✅ Réalisée — ce dépôt |
| **2 — Spring Boot & API REST** | API REST, JPA, PostgreSQL, Spring Security |
| **3 — CQRS & événements** | Domain Events, Spring Events, séparation Commands/Queries stricte |
| **4 — Production & cloud** | Docker, CI/CD, déploiement AWS, observabilité |
| **5 — Microservices** | Découpage par bounded context, communication asynchrone |

---

## Auteur

**Bogra Akonega Luc** — Développeur full-stack en transition vers l'architecture logicielle Java/Cloud.

- Profil PHP/Laravel (5+ ans) — Vue.js, Inertia.js, Stripe, infrastructures cloud
- Formation continue : *Software Architecture* (OpenClassRoom), *Clean Architecture* (Pluralsight)
- LinkedIn : [linkedin.com/in/luc-bogra](https://linkedin.com/in/luc-bogra)
- GitHub : [github.com/lucbogra](https://github.com/lucbogra)

NeoBank est mon projet vitrine pour démontrer la maîtrise de la Clean Architecture appliquée à un domaine métier riche, en Java moderne.
