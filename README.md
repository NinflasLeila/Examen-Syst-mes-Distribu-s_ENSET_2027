# Examen blanc– Système distribué Event Sourcing + CQRS

Gestion de commandes avec **Spring Boot / Spring Cloud**, **Axon Framework + Axon Server** (Event Store),
**MySQL** (côté Query), **Kafka + Kafka Streams** (analytics), **Keycloak** (OAuth2/OIDC) et un frontend HTML/JS.

## 1. Architecture technique

```
                     ┌──────────┐   login    ┌──────────┐
   Navigateur ─────► │ Frontend │──────────► │ Keycloak │
                     │ (nginx)  │            └──────────┘
                     └────┬─────┘                  ▲ JWT (clés publiques)
                          │ /api  + Bearer token   │
                     ┌────▼─────┐   ┌───────────┐  │
                     │ Gateway  │◄─►│  Eureka   │──┘
                     └─┬──┬──┬──┘   └───────────┘
        ┌──────────────┘  │  └──────────────┐          ┌─────────────┐
┌───────▼──────┐  ┌───────▼──────┐  ┌───────▼──────┐   │  Analytics  │
│ Customer-Svc │  │ Inventory-Svc│  │  Order-Svc   │──►│ Kafka Streams│
│ cmd │ query  │  │ cmd │ query  │  │ cmd │ query  │ K │ (fenêtre 5s)│
└──┬───────┬───┘  └──┬───────┬───┘  └──┬───────┬───┘ A └─────────────┘
   │events │SQL      │events │SQL      │events │SQL  F
   ▼       ▼         ▼       ▼         ▼       ▼     K
 ┌──────────────────────┐   ┌──────────┐              A
 │ Axon Server          │   │  MySQL   │   (topic "orders")
 │ (Event Store + bus)  │   │ 3 bases  │
 └──────────────────────┘   └──────────┘
```

- **Côté Command** : un `Aggregate` reçoit la commande et produit un événement, stocké dans **Axon Server** (Event Sourcing).
- **Côté Query** : une `Projection` écoute les événements et met à jour une table **MySQL** ; les `GET` lisent cette table via le `QueryGateway`.
- **Order-Service** publie en plus chaque commande (montant) dans le topic Kafka `orders`.
- **Analytics-Service** calcule avec Kafka Streams le **nombre** et le **total** des commandes par fenêtre de 5 secondes.
- Chaque microservice métier regroupe les deux parties (command/query) dans des classes séparées, découplées par les événements.

## 2. Diagramme de classes

```mermaid
classDiagram
  class Customer { id; name; address; email; phone }
  class Category { id; name; description }
  class Product { id; name; price; quantity; state; categoryId }
  class ProductState { <<enum>> DISPONIBLE; RUPTURE; PRODUCTION; ABANDON }
  class OrderEntity { id; orderDate; deliveryDate; deliveryAddress; status; total; customerId }
  class OrderLine { lineId; quantity; unitPrice; discount; productId }
  class OrderStatus { <<enum>> CREE; ACTIVEE; ABANDONNEE; EN_PREPARATION; EXPEDIEE; LIVREE }
  Category "1" --> "*" Product
  Product --> ProductState
  Customer "1" --> "*" OrderEntity
  OrderEntity "1" *-- "*" OrderLine
  OrderLine "*" --> "1" Product
  OrderEntity --> OrderStatus
```

## 3. Structure du projet

| Dossier | Rôle | Port |
|---|---|---|
| `discovery-service` | Eureka | 8761 |
| `gateway-service` | Spring Cloud Gateway + sécurité JWT | 8888 |
| `customer-service` | Clients (command + query) | 8081 |
| `inventory-service` | Catégories et produits | 8082 |
| `order-service` | Commandes + producteur Kafka | 8083 |
| `analytics-service` | Kafka Streams | 8084 |
| `frontend` | Page HTML/JS servie par nginx | 3000 |
| `keycloak` | Realm `tp` (user / user) | 8080 |

Dans chaque service : `Commands` / `Events` / `...Aggregate` (côté command) et entité JPA / `...Projection` (côté query) / `...Controller`.

## 4. Lancement (Axon Server, Kafka, MySQL, Keycloak + tous les services)

```bash
docker compose up --build
```

Patienter 1 à 2 minutes (les services redémarrent tant que leurs dépendances ne sont pas prêtes).

- Frontend : http://localhost:3000 (se connecter avec `user` / `user`)
- Axon Server (events) : http://localhost:8024
- Eureka : http://localhost:8761
- Keycloak : http://localhost:8080 (admin / admin)

## 5. Test rapide en ligne de commande

```bash
TOKEN=$(curl -s -d "grant_type=password&client_id=frontend&username=user&password=user" \
  http://localhost:8080/realms/tp/protocol/openid-connect/token | jq -r .access_token)

# créer un client
curl -X POST localhost:8888/customer-service/customers -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Ali","address":"Casablanca","email":"ali@mail.com","phone":"0600000000"}'

# lister les clients
curl localhost:8888/customer-service/customers -H "Authorization: Bearer $TOKEN"

# analytics (nombre + total des commandes par fenêtre de 5 s)
curl localhost:8888/analytics-service/analytics -H "Authorization: Bearer $TOKEN"
```

Endpoints (via la gateway `http://localhost:8888/<service>/...`) :

- `customer-service` : `POST/GET /customers`, `PUT/GET /customers/{id}`
- `inventory-service` : `POST/GET /categories`, `POST/GET /products`, `PUT/GET /products/{id}`
- `order-service` : `POST/GET /orders`, `PUT /orders/{id}/status?status=LIVREE`, `GET /orders/{id}`
- `analytics-service` : `GET /analytics`

## 6. Simplifications

- Pas de Config Service (la configuration est dans chaque `application.properties`).
- Pas de lien métier automatique entre services (ex. décrémenter le stock à la commande).
- Sécurité : JWT Keycloak vérifié uniquement au niveau de la Gateway ; le frontend utilise le flux « password » pour rester simple.

## Author : NINEFLAS Leila
