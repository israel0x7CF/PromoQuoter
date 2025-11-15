# PromoQuoter - Cart Pricing & Promotion Service
## overview
A Spring Boot REST service that calculates cart prices with pluggable promotion rules and handles inventory reservation with idempotency support.

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.9
### Installation & Running
```bash
# Clone and navigate to project
cd promo-quoter
# Build the application
mvn clean install
# Run the application
mvn spring-boot:run
```
## Sample Curl Requests
``` bash
# create product
curl -X POST http://localhost:8080/products/ \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Gaming Laptop",
    "productCategory": "ELECTRONICS",
    "price": 1299.99,
    "stock": 50
  }'
# create promotion Percentage off category
curl -X POST http://localhost:8080/promotions \
  -H "Content-Type: application/json" \
  -d '{
    "promotionType": "PERCENT_OFF_CATEGORY",
    "targetCategory": "ELECTRONICS",
    "discountPercent": 15.00,
    "priority": 1,
    "isActive": true
  }'
# create promotion Buy-X-GET-Y
curl -X POST http://localhost:8080/promotions   -H "Content-Type: application/json"   -d '{
    "promotionType": "BUY_X_GET_Y",
    "targetProductId": 1,
    "buyX": 2,
    "getY": 1,
    "priority": 2,
    "isActive": true
  }'
# cart quote
curl -X POST http://localhost:8080/cart/quote \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {
        "productId": 1,
        "quantity": 3
      }
    ],
    "customerSegment": "REGULAR"
  }'
# idempotent confirm order
curl -X POST http://localhost:8080/cart/confirm \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: client123-order-001" \
  -d '{
    "items": [
      {
        "productId": 1,
        "quantity": 2
      }
    ],
    "customerSegment": "REGULAR"
  }'
```