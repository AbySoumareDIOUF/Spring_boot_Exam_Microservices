# Microservices Persons - Spring Boot, Kafka, MySQL

## Architecture
- **MS-A**: Gestion des personnes (port 8081)
- **MS-B**: Calcul des âges (port 8082)
- **MySQL**: Deux bases séparées (ports 3306 et 3307)
- **Kafka**: Messagerie (port 9092)
- **Base de données**: microservice_a_db et ms_b_db
les tables sont générées automatiquement avec jpa hibernate
## Démarrage

### 1. Démarrer l'infrastructure
```bash
docker-compose up -d