# Examen Systèmes Distribués Agentiques

Niema El-Achaoui — II-BDCC, ENSET Mohammedia — Pr. Mohamed Youssfi

POC bancaire permettant aux clients de gérer leurs bénéficiaires et leurs virements, basé sur une architecture micro-services avec les patterns CQRS et Event Sourcing (Axon Framework, Axon Server), et un assistant conversationnel connecté aux services métier via MCP.

## Modules

| Module | Port | Rôle |
|---|---|---|
| beneficiary-service | 8081 | Gestion des bénéficiaires (CQRS / Event Sourcing, serveur MCP) |
| transfer-service | 8082 | Gestion des virements et de leurs états (CQRS / Event Sourcing, serveur MCP) |
| chatbot-service | 8083 | Assistant conversationnel Spring AI (OpenAI) et client MCP |
| Axon Server | 8024 / 8124 | Event Store et bus de commandes, d'événements et de requêtes |

## Technologies

Java 21, Spring Boot 3.4.5, Spring Cloud 2024.0.1, Axon Framework 4.11.2, Spring AI 1.0.0, H2.

## Lancement

1. Axon Server : `java -jar -Daxoniq.axonserver.standalone=true axonserver.jar`
2. `BeneficiaryServiceApplication`, puis `TransferServiceApplication`
3. `ChatbotServiceApplication` : créer `chatbot-service/src/main/resources/secrets.properties` contenant `spring.ai.openai.api-key=...`

## API

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/beneficiaries` | Créer un bénéficiaire |
| PUT | `/commands/beneficiaries/{id}` | Modifier un bénéficiaire |
| GET | `/queries/beneficiaries` | Liste des bénéficiaires |
| POST | `/commands/transfers` | Créer un virement |
| PUT | `/commands/transfers/{id}/status/{status}` | Changer l'état d'un virement |
| GET | `/queries/transfers` | Liste des virements |
| GET | `/chat?query=...` | Poser une question à l'assistant |

## Règles métier

- Bénéficiaire : nom et type obligatoires, RIB valide (24 chiffres, clé entre 01 et 97).
- Virement : montant strictement supérieur à 100 DH, solde suffisant, création à l'état PENDING.
- Transitions : PENDING → EXECUTED, REJECTED ou CANCELED ; ces trois états sont finaux.
