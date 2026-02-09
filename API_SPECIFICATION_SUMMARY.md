# Loyalty Rewards API Specification - Summary

## 📋 Overview

This document provides a comprehensive summary of the **Loyalty Rewards API Specification** generated from the JIRA stories for the E-Commerce Checkout Enhancements - Loyalty Rewards Module.

**Specification Format**: OpenAPI 3.0.3  
**File**: `loyalty-rewards-api-spec.yaml`  
**Version**: 1.0.0

---

## 🎯 API Scope

The API specification covers all functional requirements from the Business Requirement Document (BRD) and JIRA stories:

### **Core Features**
1. ✅ User eligibility validation (logged in + minimum 500 points)
2. ✅ Points-to-dollar conversion (100 points = $1.00 USD)
3. ✅ Maximum redemption limit (5,000 points / $50.00 per transaction)
4. ✅ Cart minimum validation ($20.00 subtotal requirement)
5. ✅ Partial payment support (Credit Card / PayPal)
6. ✅ Automatic refund on order cancellation (within 24 hours)
7. ✅ Points expiration management (12-month rule)
8. ✅ Transaction history and audit trail

### **Business Rules Enforced**
- ✅ Points cannot be used for shipping or taxes
- ✅ Points expire 12 months after earned date
- ✅ No points earned on transactions where points were redeemed
- ✅ Balance validation (cannot exceed available points)

---

## 🔗 API Endpoints

The specification defines **9 RESTful endpoints** organized into 4 functional groups:

### **1. Loyalty Points Management** (2 endpoints)

#### `GET /loyalty/balance`
- **Purpose**: Retrieve user's current loyalty points balance
- **Authentication**: Required (Bearer Token)
- **Key Features**:
  - Returns only non-expired points (earned within last 12 months)
  - Indicates eligibility for redemption (minimum 500 points)
  - Shows points expiring in next 30 days
- **Response Codes**: 200, 401, 500

#### `GET /loyalty/expiring`
- **Purpose**: Get points expiring within specified timeframe
- **Authentication**: Required (Bearer Token)
- **Parameters**: `daysAhead` (1-365, default: 30)
- **Key Features**:
  - Returns batches of expiring points with dates
  - Helps users plan redemptions before expiration
- **Response Codes**: 200, 401, 500

---

### **2. Points Redemption** (4 endpoints)

#### `POST /loyalty/eligibility`
- **Purpose**: Validate redemption eligibility before applying points
- **Authentication**: Required (Bearer Token)
- **Request Body**:
  ```json
  {
    "pointsToRedeem": 1000,
    "cartSubtotal": 75.00
  }
  ```
- **Validation Rules**:
  - User must be logged in
  - Minimum 500 points balance
  - Cart subtotal ≥ $20.00
  - Points ≤ available balance
  - Points ≤ 5,000 maximum
- **Response Codes**: 200, 400, 401, 500

#### `POST /loyalty/redeem`
- **Purpose**: Apply loyalty points as discount to order
- **Authentication**: Required (Bearer Token)
- **Request Body**:
  ```json
  {
    "orderId": "order-abc123",
    "pointsToRedeem": 3000,
    "cartSubtotal": 29.99
  }
  ```
- **Key Features**:
  - Converts points to USD (100 points = $1.00)
  - Deducts points from user balance
  - Indicates if secondary payment required
  - Returns accepted payment methods for remaining balance
- **Response Codes**: 200, 400, 401, 422, 500

#### `GET /loyalty/conversion`
- **Purpose**: Calculate dollar discount for given points
- **Authentication**: Required (Bearer Token)
- **Parameters**: `points` (0-5000)
- **Response Example**:
  ```json
  {
    "points": 2500,
    "discountAmount": 25.00,
    "conversionRate": 100,
    "currency": "USD"
  }
  ```
- **Response Codes**: 200, 400, 401, 500

#### `POST /orders/{orderId}/payment`
- **Purpose**: Complete payment with secondary method (Credit Card/PayPal)
- **Authentication**: Required (Bearer Token)
- **Request Body**:
  ```json
  {
    "paymentMethod": "CREDIT_CARD",
    "amount": 75.00,
    "paymentDetails": {
      "cardToken": "tok_visa_4242",
      "cardLast4": "4242",
      "cardBrand": "VISA"
    }
  }
  ```
- **Key Features**:
  - Processes remaining balance after points discount
  - Creates split payment transaction record
  - Supports Credit Card and PayPal
- **Response Codes**: 200, 400, 401, 402, 500

---

### **3. Refunds & Cancellations** (1 endpoint)

#### `POST /orders/{orderId}/cancel`
- **Purpose**: Cancel order and automatically refund loyalty points
- **Authentication**: Required (Bearer Token)
- **Request Body**:
  ```json
  {
    "reason": "Changed mind",
    "cancellationType": "USER_INITIATED"
  }
  ```
- **Key Features**:
  - Refunds points within 24 hours
  - Updates user's points balance
  - Logs refund transaction in history
- **Response Codes**: 200, 400, 401, 404, 409, 500

---

### **4. Transaction History** (1 endpoint)

#### `GET /loyalty/transactions`
- **Purpose**: Retrieve points transaction history
- **Authentication**: Required (Bearer Token)
- **Query Parameters**:
  - `startDate` (optional): Filter from date
  - `endDate` (optional): Filter until date
  - `transactionType` (optional): EARNED, REDEEMED, REFUNDED, EXPIRED
  - `page` (default: 1): Page number
  - `limit` (default: 20, max: 100): Items per page
- **Key Features**:
  - Paginated results
  - Filterable by date range and type
  - Shows all point movements (earnings, redemptions, refunds, expirations)
- **Response Codes**: 200, 401, 500

---

## 🔒 Security

### **Authentication**
- **Method**: Bearer Token (JWT)
- **Scheme**: HTTP Bearer Authentication
- **Required**: All endpoints require authentication
- **Token Format**: JWT obtained from authentication service

### **Authorization**
- Users can only access their own loyalty points data
- Admin endpoints (if applicable) require elevated permissions

---

## 📊 Data Models

The specification defines **17 comprehensive schemas**:

### **Core Response Models**
1. `LoyaltyBalanceResponse` - Current points balance and eligibility
2. `EligibilityCheckResponse` - Redemption validation results
3. `RedemptionResponse` - Points redemption confirmation
4. `ConversionResponse` - Points-to-dollar calculation
5. `PaymentResponse` - Split payment transaction details
6. `CancellationResponse` - Order cancellation and refund status
7. `TransactionHistoryResponse` - Points transaction history
8. `ExpiringPointsResponse` - Expiring points information

### **Request Models**
9. `EligibilityCheckRequest` - Redemption validation input
10. `RedeemPointsRequest` - Points redemption input
11. `SecondaryPaymentRequest` - Partial payment input
12. `OrderCancellationRequest` - Cancellation reason and type

### **Supporting Models**
13. `Transaction` - Individual transaction record
14. `CreditCardDetails` - Credit card payment details
15. `PayPalDetails` - PayPal payment details
16. `Pagination` - Pagination metadata
17. `ErrorResponse` - Standardized error format

---

## ⚠️ Error Handling

### **Standard HTTP Status Codes**

| Code | Description | Use Case |
|------|-------------|----------|
| 200 | OK | Successful operation |
| 400 | Bad Request | Invalid input parameters |
| 401 | Unauthorized | Missing or invalid authentication token |
| 402 | Payment Required | Payment processing failed |
| 404 | Not Found | Order or resource not found |
| 409 | Conflict | Order cannot be cancelled (already shipped) |
| 422 | Unprocessable Entity | Validation failed (exceeded limits, insufficient balance) |
| 500 | Internal Server Error | Unexpected server error |

### **Error Response Format**
```json
{
  "error": {
    "code": "INSUFFICIENT_BALANCE",
    "message": "Cannot redeem 3000 points. Current balance: 2500 points",
    "details": {
      "requestedPoints": 3000,
      "availablePoints": 2500
    },
    "timestamp": "2024-02-09T14:45:00Z"
  }
}
```

### **Error Codes Defined**
- `INSUFFICIENT_POINTS` - User has less than 500 points
- `CART_MINIMUM_NOT_MET` - Cart subtotal below $20.00
- `REDEMPTION_LIMIT_EXCEEDED` - Attempting to redeem more than 5,000 points
- `INSUFFICIENT_BALANCE` - Requested points exceed available balance
- `INVALID_POINTS_AMOUNT` - Points value out of valid range
- `PAYMENT_DECLINED` - Secondary payment method declined
- `ORDER_NOT_FOUND` - Order ID does not exist
- `CANCELLATION_NOT_ALLOWED` - Order cannot be cancelled (already shipped)
- `UNAUTHORIZED` - Authentication required
- `INVALID_TOKEN` - Token invalid or expired
- `BAD_REQUEST` - Invalid request parameters
- `INTERNAL_SERVER_ERROR` - Unexpected server error

---

## 📝 Request/Response Examples

### **Example 1: Check Eligibility**

**Request:**
```http
POST /loyalty/eligibility
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "pointsToRedeem": 1000,
  "cartSubtotal": 75.00
}
```

**Response (200 OK):**
```json
{
  "eligible": true,
  "discountAmount": 10.00,
  "remainingBalance": 1500,
  "validationMessages": []
}
```

---

### **Example 2: Redeem Points (Partial Payment)**

**Request:**
```http
POST /loyalty/redeem
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "orderId": "order-xyz789",
  "pointsToRedeem": 5000,
  "cartSubtotal": 125.00
}
```

**Response (200 OK):**
```json
{
  "redemptionId": "redeem-002",
  "orderId": "order-xyz789",
  "pointsRedeemed": 5000,
  "discountAmount": 50.00,
  "remainingBalance": 75.00,
  "requiresSecondaryPayment": true,
  "acceptedPaymentMethods": ["CREDIT_CARD", "PAYPAL"],
  "newPointsBalance": 0,
  "timestamp": "2024-02-09T14:35:00Z"
}
```

---

### **Example 3: Complete Secondary Payment**

**Request:**
```http
POST /orders/order-xyz789/payment
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "paymentMethod": "CREDIT_CARD",
  "amount": 75.00,
  "paymentDetails": {
    "cardToken": "tok_visa_4242",
    "cardLast4": "4242",
    "cardBrand": "VISA"
  }
}
```

**Response (200 OK):**
```json
{
  "transactionId": "txn-456789",
  "orderId": "order-xyz789",
  "totalAmount": 125.00,
  "pointsDiscount": 50.00,
  "secondaryPaymentAmount": 75.00,
  "paymentMethod": "CREDIT_CARD",
  "status": "COMPLETED",
  "timestamp": "2024-02-09T15:10:00Z"
}
```

---

### **Example 4: Cancel Order and Refund Points**

**Request:**
```http
POST /orders/order-abc123/cancel
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "reason": "Changed mind",
  "cancellationType": "USER_INITIATED"
}
```

**Response (200 OK):**
```json
{
  "orderId": "order-abc123",
  "status": "CANCELLED",
  "pointsRefunded": 3000,
  "refundStatus": "PENDING",
  "estimatedRefundTime": "2024-02-10T15:20:00Z",
  "newPointsBalance": 3500,
  "timestamp": "2024-02-09T15:20:00Z"
}
```

---

## 🔄 Workflow Examples

### **Workflow 1: Full Order Coverage with Points**

1. **Check Balance**: `GET /loyalty/balance`
   - User has 3,500 points
   - Eligible for redemption

2. **Validate Eligibility**: `POST /loyalty/eligibility`
   - Points to redeem: 3,000
   - Cart subtotal: $29.99
   - Result: Eligible ✅

3. **Redeem Points**: `POST /loyalty/redeem`
   - Discount applied: $30.00
   - Remaining balance: $0.00
   - No secondary payment required ✅

4. **Order Completed**: Points deducted, order confirmed

---

### **Workflow 2: Partial Payment with Credit Card**

1. **Check Balance**: `GET /loyalty/balance`
   - User has 5,000 points
   - Eligible for redemption

2. **Validate Eligibility**: `POST /loyalty/eligibility`
   - Points to redeem: 5,000 (maximum)
   - Cart subtotal: $125.00
   - Result: Eligible ✅

3. **Redeem Points**: `POST /loyalty/redeem`
   - Discount applied: $50.00
   - Remaining balance: $75.00
   - Secondary payment required ⚠️

4. **Complete Payment**: `POST /orders/{orderId}/payment`
   - Payment method: Credit Card
   - Amount charged: $75.00
   - Status: COMPLETED ✅

5. **Order Completed**: Split payment recorded (points + card)

---

### **Workflow 3: Order Cancellation and Refund**

1. **User Cancels Order**: `POST /orders/{orderId}/cancel`
   - Reason: "Changed mind"
   - Points used: 3,000

2. **Automatic Refund Initiated**:
   - Refund status: PENDING
   - Estimated completion: Within 24 hours
   - Points credited back: 3,000

3. **Refund Completed** (within 24 hours):
   - New balance: 3,500 points
   - Transaction logged in history

4. **User Notified**: Refund confirmation sent

---

## 📐 Design Principles

The API specification follows industry best practices:

### **RESTful Design**
- ✅ Resource-based URLs (`/loyalty/balance`, `/orders/{orderId}/cancel`)
- ✅ Standard HTTP methods (GET, POST)
- ✅ Proper use of HTTP status codes
- ✅ Stateless operations

### **Naming Conventions**
- ✅ Kebab-case for URLs (`/loyalty/expiring`)
- ✅ camelCase for JSON properties (`pointsToRedeem`, `cartSubtotal`)
- ✅ UPPER_SNAKE_CASE for enums (`CREDIT_CARD`, `USER_INITIATED`)
- ✅ Descriptive operation IDs (`getLoyaltyBalance`, `redeemPoints`)

### **Data Validation**
- ✅ Required fields clearly marked
- ✅ Data type constraints (minimum, maximum, pattern)
- ✅ Enum values for fixed options
- ✅ Format specifications (date-time, email, double)

### **Documentation**
- ✅ Comprehensive descriptions for all endpoints
- ✅ Multiple examples for each operation
- ✅ Clear error scenarios documented
- ✅ Business rules explained in context

---

## 🛠️ Implementation Guidance

### **Backend Development Tasks** (from JIRA Stories)

1. **Loyalty Points Service**
   - Implement `GET /loyalty/balance` endpoint
   - Implement `GET /loyalty/expiring` endpoint
   - Create `LoyaltyService` class
   - Add points expiration logic (12-month rule)

2. **Redemption Service**
   - Implement `POST /loyalty/eligibility` endpoint
   - Implement `POST /loyalty/redeem` endpoint
   - Implement `GET /loyalty/conversion` endpoint
   - Create `PointsConversionService` class
   - Add validation logic (minimum 500 points, max 5,000, cart minimum $20)

3. **Payment Service**
   - Implement `POST /orders/{orderId}/payment` endpoint
   - Update payment gateway integration (Stripe/PayPal)
   - Create split payment transaction records

4. **Refund Service**
   - Implement `POST /orders/{orderId}/cancel` endpoint
   - Create `refundPoints()` service method
   - Add order cancellation event listener
   - Implement 24-hour refund processing

5. **Transaction History**
   - Implement `GET /loyalty/transactions` endpoint
   - Add pagination support
   - Implement filtering by date and type

### **Database Schema Requirements**

```sql
-- Loyalty Points Table
CREATE TABLE loyalty_points (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL,
  points INTEGER NOT NULL,
  earned_date TIMESTAMP NOT NULL,
  expiration_date TIMESTAMP NOT NULL,
  status VARCHAR(20) NOT NULL, -- ACTIVE, EXPIRED, REDEEMED
  created_at TIMESTAMP DEFAULT NOW()
);

-- Redemption Transactions Table
CREATE TABLE redemption_transactions (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL,
  order_id UUID NOT NULL,
  points_redeemed INTEGER NOT NULL,
  discount_amount DECIMAL(10,2) NOT NULL,
  transaction_type VARCHAR(20) NOT NULL, -- REDEEMED, REFUNDED
  created_at TIMESTAMP DEFAULT NOW()
);

-- Orders Table (additional fields)
ALTER TABLE orders ADD COLUMN points_redeemed BOOLEAN DEFAULT FALSE;
ALTER TABLE orders ADD COLUMN points_discount DECIMAL(10,2) DEFAULT 0.00;
```

### **Testing Requirements** (from JIRA Sub-tasks)

1. **Unit Tests**
   - Eligibility validation logic (logged in, 500+ points, cart minimum)
   - Points conversion edge cases (0, 100, 5000, 5001 points)
   - Refund workflow

2. **Integration Tests**
   - End-to-end redemption flow
   - Split payment processing
   - Order cancellation and refund

3. **API Contract Tests**
   - Validate all endpoints against OpenAPI spec
   - Test request/response schemas
   - Verify error responses

---

## 📦 Deliverables

### **Files Generated**

1. ✅ **loyalty-rewards-api-spec.yaml**
   - Complete OpenAPI 3.0.3 specification
   - 9 endpoints with full documentation
   - 17 data schemas
   - Multiple request/response examples
   - Comprehensive error handling

2. ✅ **API_SPECIFICATION_SUMMARY.md** (this document)
   - High-level overview
   - Endpoint catalog
   - Workflow examples
   - Implementation guidance

### **Ready for Use With**

- ✅ **Swagger UI**: Interactive API documentation
- ✅ **Postman**: Import spec for API testing
- ✅ **Code Generators**: Generate server stubs and client SDKs
- ✅ **API Gateways**: Configure routing and validation
- ✅ **Contract Testing**: Validate implementation against spec

---

## 🎯 Coverage Matrix

### **JIRA Stories → API Endpoints Mapping**

| JIRA Story | API Endpoint(s) | Status |
|------------|----------------|--------|
| Implement User Login & Points Balance Check | `GET /loyalty/balance` | ✅ Covered |
| Implement Cart Minimum Validation | `POST /loyalty/eligibility` | ✅ Covered |
| Build Points-to-Dollar Conversion Engine | `GET /loyalty/conversion`, `POST /loyalty/redeem` | ✅ Covered |
| Apply Points Discount to Cart Total | `POST /loyalty/redeem` | ✅ Covered |
| Implement Partial Payment Detection | `POST /loyalty/redeem` | ✅ Covered |
| Integrate Credit Card & PayPal for Remaining Balance | `POST /orders/{orderId}/payment` | ✅ Covered |
| Implement Automatic Points Refund on Order Cancellation | `POST /orders/{orderId}/cancel` | ✅ Covered |
| Enforce Points Cannot Pay for Shipping/Taxes | Business logic (documented in spec) | ✅ Covered |
| Implement Points Expiration (12 Month Rule) | `GET /loyalty/balance`, `GET /loyalty/expiring` | ✅ Covered |
| Prevent Points Earning on Points-Redeemed Transactions | Business logic (documented in spec) | ✅ Covered |

### **Functional Requirements Coverage**

| Requirement | API Implementation | Status |
|-------------|-------------------|--------|
| F-01: Eligibility (logged in + 500 points) | `POST /loyalty/eligibility` validation | ✅ |
| F-02: Conversion rate (100 points = $1.00) | `GET /loyalty/conversion` | ✅ |
| F-03: Maximum redemption (5,000 points) | `POST /loyalty/redeem` validation | ✅ |
| F-04: Balance validation | `POST /loyalty/eligibility` | ✅ |
| F-05: Cart minimum ($20.00) | `POST /loyalty/eligibility` validation | ✅ |
| F-06: Partial payment (Card/PayPal) | `POST /orders/{orderId}/payment` | ✅ |
| F-07: Refund policy (24-hour) | `POST /orders/{orderId}/cancel` | ✅ |

---

## 🚀 Next Steps

### **For Backend Team**
1. Review OpenAPI specification
2. Generate server stubs using OpenAPI Generator
3. Implement service layer based on JIRA sub-tasks
4. Write unit and integration tests
5. Deploy to staging environment

### **For Frontend Team**
1. Import spec into Postman for testing
2. Generate TypeScript/JavaScript client SDK
3. Implement UI components based on API responses
4. Handle error scenarios gracefully

### **For QA Team**
1. Set up contract testing with Pact or similar
2. Validate API responses against schema
3. Test all error scenarios
4. Perform load testing on redemption endpoints

### **For DevOps Team**
1. Configure API Gateway with spec
2. Set up rate limiting and throttling
3. Implement monitoring and alerting
4. Configure CORS and security headers

---

## 📞 Support

For questions or clarifications regarding this API specification:

- **API Team**: api-support@ecommerce.com
- **JIRA Project**: ECOM (E-Commerce Checkout Enhancements)
- **Feature ID**: REQ-LR-2026
- **Specification Version**: 1.0.0

---

## ✅ Status

**API Specification Status**: ✅ **COMPLETE**

- ✅ All JIRA stories mapped to endpoints
- ✅ All functional requirements covered
- ✅ All business rules documented
- ✅ Request/response schemas defined
- ✅ Error handling standardized
- ✅ Examples provided for all operations
- ✅ Security requirements specified
- ✅ Ready for implementation

---

*Generated from JIRA Stories - E-Commerce Checkout Enhancements - Loyalty Rewards Module*  
*Date: 2024-02-09*  
*OpenAPI Version: 3.0.3*
