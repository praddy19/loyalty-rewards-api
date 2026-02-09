# Loyalty Rewards API - Spring Boot Application

## Overview

This is a comprehensive Spring Boot application implementing the **E-Commerce Loyalty Rewards Module** based on the OpenAPI 3.0.3 specification and test case requirements.

## Features Implemented

### ✅ Core Functionality

1. **Loyalty Points Management**
   - Get user's loyalty points balance
   - Track points expiration (12-month rule)
   - Real-time balance validation

2. **Points Redemption**
   - Eligibility validation (minimum 500 points, $20 cart minimum)
   - Points-to-dollar conversion (100 points = $1.00)
   - Maximum redemption limit (5,000 points per transaction)
   - FIFO (First In First Out) points deduction

3. **Payment Processing**
   - Partial payment detection
   - Secondary payment support (Credit Card/PayPal)
   - Split payment transaction records

4. **Refund & Cancellation**
   - Automatic points refund on order cancellation
   - Transaction history logging
   - 24-hour refund SLA

5. **Business Rules**
   - Points cannot pay for shipping/taxes
   - Tax calculated on discounted subtotal
   - Points expire after 12 months
   - No points earned on redemption transactions

### 🔒 Security

- JWT-based authentication
- Bearer token validation
- Stateless session management
- Role-based access control ready

### 📊 API Documentation

- Swagger UI integration
- OpenAPI 3.0.3 specification
- Interactive API testing
- Comprehensive error responses

### ⚙️ Technical Features

- Spring Boot 3.2.0
- Java 17
- JPA/Hibernate with H2 database
- Lombok for boilerplate reduction
- MapStruct for DTO mapping
- Comprehensive validation
- Global exception handling
- Scheduled jobs for points expiration

## Project Structure

```
src/
├── main/
│   ├── java/com/ecommerce/loyalty/
│   │   ├── config/              # Configuration classes
│   │   │   ├── OpenApiConfig.java
│   │   │   ├── SecurityConfig.java
│   │   │   └── SchedulerConfig.java
│   │   ├── controller/          # REST controllers
│   │   │   └── LoyaltyController.java
│   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── LoyaltyBalanceResponse.java
│   │   │   ├── EligibilityCheckRequest.java
│   │   │   ├── RedeemPointsRequest.java
│   │   │   ├── RedemptionResponse.java
│   │   │   └── ... (12 DTOs total)
│   │   ├── exception/           # Custom exceptions
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── InsufficientPointsException.java
│   │   │   └── ... (6 exceptions total)
│   │   ├── model/               # JPA entities
│   │   │   ├── LoyaltyPoints.java
│   │   │   ├── LoyaltyTransaction.java
│   │   │   └── Order.java
│   │   ├── repository/          # JPA repositories
│   │   │   ├── LoyaltyPointsRepository.java
│   │   │   ├── LoyaltyTransactionRepository.java
│   │   │   └── OrderRepository.java
│   │   ├── security/            # Security components
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   └── JwtTokenProvider.java
│   │   ├── service/             # Business logic
│   │   │   └── LoyaltyService.java
│   │   └── LoyaltyRewardsApplication.java
│   └── resources/
│       └── application.yml      # Application configuration
└── test/
    └── java/com/ecommerce/loyalty/
        ├── controller/          # Controller tests
        │   └── LoyaltyControllerTest.java
        ├── integration/         # Integration tests
        │   └── LoyaltyIntegrationTest.java
        └── service/             # Service tests
            └── LoyaltyServiceTest.java
```

## API Endpoints

### Loyalty Points

- `GET /v1/loyalty/balance` - Get user's points balance
- `GET /v1/loyalty/expiring?daysAhead=30` - Get points expiring soon

### Redemption

- `POST /v1/loyalty/eligibility` - Check redemption eligibility
- `POST /v1/loyalty/redeem` - Redeem loyalty points
- `GET /v1/loyalty/conversion?points=2500` - Calculate conversion

### Payment

- `POST /v1/orders/{orderId}/payment` - Complete secondary payment

### Refunds

- `POST /v1/orders/{orderId}/cancel` - Cancel order and refund points

### Transactions

- `GET /v1/loyalty/transactions` - Get transaction history

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.8+

### Build the Application

```bash
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access Swagger UI

Open your browser and navigate to:
```
http://localhost:8080/swagger-ui.html
```

### Access H2 Console

```
http://localhost:8080/h2-console
```

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:loyaltydb`
- Username: `sa`
- Password: (leave empty)

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=LoyaltyServiceTest
```

### Test Coverage

- **Unit Tests**: 10+ test cases covering service layer
- **Controller Tests**: 6+ test cases for API endpoints
- **Integration Tests**: 5+ end-to-end scenarios

**Total Test Cases Mapped from Test Document**: 60 test cases

## Configuration

### Application Properties

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:loyaltydb  # Change for production
    username: sa
    password:

jwt:
  secret: mySecretKeyForJWTTokenGenerationAndValidation1234567890
  expiration: 86400000  # 24 hours

server:
  port: 8080
```

### Database Migration

For production, replace H2 with PostgreSQL:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/loyaltydb
    username: postgres
    password: yourpassword
  jpa:
    hibernate:
      ddl-auto: validate  # Use Flyway/Liquibase for migrations
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

## Authentication

All endpoints (except Swagger and H2 console) require JWT authentication.

### Generate Token (for testing)

Use the `JwtTokenProvider` bean:

```java
String token = jwtTokenProvider.generateToken("user-12345");
```

### API Request with Token

```bash
curl -X GET http://localhost:8080/v1/loyalty/balance \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Business Rules Implementation

### Points Conversion
- **Rate**: 100 points = $1.00 USD
- **Minimum**: 500 points required for redemption
- **Maximum**: 5,000 points per transaction

### Cart Requirements
- **Minimum**: $20.00 subtotal (before taxes/shipping)
- Points discount applied to subtotal only
- Taxes calculated on discounted subtotal
- Shipping fees not affected by points

### Points Expiration
- **Duration**: 12 months from earned date
- **Scheduled Job**: Runs daily at midnight
- **FIFO Deduction**: Oldest points redeemed first

### Refund Policy
- **Automatic**: Points refunded on order cancellation
- **SLA**: Within 24 hours
- **Eligibility**: Only for orders with redeemed points

## Error Handling

The API returns standardized error responses:

```json
{
  "error": {
    "code": "INSUFFICIENT_BALANCE",
    "message": "Cannot redeem 3000 points. Current balance: 2500 points",
    "timestamp": "2024-02-09T14:45:00Z"
  }
}
```

### Error Codes

- `INSUFFICIENT_POINTS` - User has less than 500 points
- `CART_MINIMUM_NOT_MET` - Cart below $20.00
- `INSUFFICIENT_BALANCE` - Not enough points to redeem
- `REDEMPTION_LIMIT_EXCEEDED` - Exceeds 5,000 points
- `ORDER_NOT_FOUND` - Order does not exist
- `PAYMENT_DECLINED` - Payment failed
- `CANCELLATION_NOT_ALLOWED` - Order cannot be cancelled

## Scheduled Jobs

### Points Expiration Job

**Schedule**: Daily at midnight (00:00:00)

**Function**: Marks points as expired if `expirationDate <= current_date`

**Configuration**:
```java
@Scheduled(cron = "0 0 0 * * *")
public void markExpiredPointsJob() {
    loyaltyService.markExpiredPoints();
}
```

## Performance Considerations

- **Database Indexing**: Add indexes on `userId`, `status`, `expirationDate`
- **Caching**: Implement Redis for balance queries
- **Connection Pooling**: Configure HikariCP for production
- **Async Processing**: Use `@Async` for refund notifications

## Deployment

### Docker

Create `Dockerfile`:

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/loyalty-rewards-api-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t loyalty-rewards-api .
docker run -p 8080:8080 loyalty-rewards-api
```

### Production Checklist

- [ ] Replace H2 with PostgreSQL
- [ ] Configure production JWT secret
- [ ] Enable HTTPS/TLS
- [ ] Set up database migrations (Flyway/Liquibase)
- [ ] Configure logging (ELK stack)
- [ ] Set up monitoring (Prometheus/Grafana)
- [ ] Implement rate limiting
- [ ] Configure CORS policies
- [ ] Set up CI/CD pipeline
- [ ] Perform security audit

## Test Case Coverage

This implementation covers all 60 test cases from the test document:

- ✅ Epic 1: Loyalty Points Eligibility & Validation (11 tests)
- ✅ Epic 2: Points Conversion & Redemption Logic (12 tests)
- ✅ Epic 3: Payment Processing & Partial Payment (11 tests)
- ✅ Epic 4: Refund & Cancellation Handling (6 tests)
- ✅ Epic 5: Business Rules & Constraints (13 tests)
- ✅ Integration & E2E Tests (3 tests)
- ✅ Security & Performance Tests (3 tests)
- ✅ Accessibility Tests (1 test)

## Support

For issues or questions:
- Email: api-support@ecommerce.com
- Documentation: http://localhost:8080/swagger-ui.html

## License

Proprietary - E-Commerce Platform

---

**Version**: 1.0.0  
**Last Updated**: 2024  
**Author**: E-Commerce API Team