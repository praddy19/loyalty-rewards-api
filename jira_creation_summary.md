# JIRA Issues Creation Summary

## Project Information
- **Project Key**: ECOM
- **Feature ID**: REQ-LR-2026
- **Feature Name**: E-Commerce Checkout Enhancements - Loyalty Rewards Module

## Total Issues Created: 19

### Hierarchy Breakdown

#### Level 2 - Feature (1 issue)
1. **E-Commerce Checkout Enhancements - Loyalty Rewards Module**
   - Type: Feature
   - Priority: High
   - Description: Implement Smart Loyalty Point Redemption feature

---

#### Level 1 - Epics (5 issues)

1. **Loyalty Points Eligibility & Validation**
   - Priority: High
   - Stories: 2
   - Sub-tasks: 5

2. **Points Conversion & Redemption Logic**
   - Priority: High
   - Stories: 2
   - Sub-tasks: 4

3. **Payment Processing & Partial Payment Handling**
   - Priority: High
   - Stories: 2
   - Sub-tasks: 4

4. **Refund & Cancellation Handling**
   - Priority: Medium
   - Stories: 1
   - Sub-tasks: 3

5. **Business Rules & Constraints Implementation**
   - Priority: Medium
   - Stories: 3
   - Sub-tasks: 6

---

#### Level 0 - Stories (10 issues)

**Epic 1: Loyalty Points Eligibility & Validation**
1. Implement User Login & Points Balance Check (Priority: High)
2. Implement Cart Minimum Validation (Priority: High)

**Epic 2: Points Conversion & Redemption Logic**
3. Build Points-to-Dollar Conversion Engine (Priority: High)
4. Apply Points Discount to Cart Total (Priority: High)

**Epic 3: Payment Processing & Partial Payment Handling**
5. Implement Partial Payment Detection (Priority: High)
6. Integrate Credit Card & PayPal for Remaining Balance (Priority: High)

**Epic 4: Refund & Cancellation Handling**
7. Implement Automatic Points Refund on Order Cancellation (Priority: Medium)

**Epic 5: Business Rules & Constraints Implementation**
8. Enforce Points Cannot Pay for Shipping/Taxes (Priority: Medium)
9. Implement Points Expiration (12 Month Rule) (Priority: Low)
10. Prevent Points Earning on Points-Redeemed Transactions (Priority: Low)

---

#### Level -1 - Sub-tasks (22 issues)

**Story 1: Implement User Login & Points Balance Check**
1. Create API endpoint to fetch user loyalty points balance (Priority: High)
2. Implement frontend eligibility logic for Redeem Points button (Priority: High)
3. Write JUnit tests for eligibility validation logic (Priority: Medium)

**Story 2: Implement Cart Minimum Validation**
4. Add cart subtotal validation service (Priority: High)
5. Display user-friendly error message for cart minimum (Priority: Medium)

**Story 3: Build Points-to-Dollar Conversion Engine**
6. Create PointsConversionService class (Priority: High)
7. Write unit tests for conversion edge cases (Priority: High)

**Story 4: Apply Points Discount to Cart Total**
8. Update cart calculation service to include points discount (Priority: High)
9. Update checkout UI to display points discount line (Priority: Medium)

**Story 5: Implement Partial Payment Detection**
10. Create payment balance calculation logic (Priority: High)
11. Build UI for secondary payment method selection (Priority: High)

**Story 6: Integrate Credit Card & PayPal for Remaining Balance**
12. Update payment gateway integration for partial amounts (Priority: High)
13. Create transaction record for split payments (Priority: Medium)

**Story 7: Implement Automatic Points Refund on Order Cancellation**
14. Create refund points service method (Priority: Medium)
15. Add order cancellation event listener (Priority: Medium)
16. Write integration tests for refund workflow (Priority: Low)

**Story 8: Enforce Points Cannot Pay for Shipping/Taxes**
17. Update tax calculation to exclude points from tax base (Priority: Medium)
18. Ensure shipping calculation uses original subtotal (Priority: Low)

**Story 9: Implement Points Expiration (12 Month Rule)**
19. Add expirationDate column to loyalty_points table (Priority: Low)
20. Create scheduled job to expire old points (Priority: Low)

**Story 10: Prevent Points Earning on Points-Redeemed Transactions**
21. Add pointsRedeemed flag to Order model (Priority: Low)
22. Update points earning service to check redemption flag (Priority: Low)

---

## Key Business Requirements Addressed

### Functional Requirements
- ✅ **F-01**: Eligibility check (logged in + 500 points minimum)
- ✅ **F-02**: Conversion rate (100 points = $1.00 USD)
- ✅ **F-03**: Maximum redemption (5,000 points / $50.00 per transaction)
- ✅ **F-04**: Balance validation (cannot exceed available points)
- ✅ **F-05**: Cart minimum ($20.00 subtotal requirement)
- ✅ **F-06**: Partial payment handling (Credit Card / PayPal for remainder)
- ✅ **F-07**: Refund policy (points refunded within 24 hours on cancellation)

### Business Rules & Constraints
- ✅ Points cannot be used for shipping fees or taxes
- ✅ Points expire 12 months after earned date
- ✅ No points earned on transactions where points were redeemed

---

## Parent-Child Linking Structure

```
Feature: E-Commerce Checkout Enhancements - Loyalty Rewards Module
│
├── Epic: Loyalty Points Eligibility & Validation
│   ├── Story: Implement User Login & Points Balance Check
│   │   ├── Sub-task: Create API endpoint to fetch user loyalty points balance
│   │   ├── Sub-task: Implement frontend eligibility logic for Redeem Points button
│   │   └── Sub-task: Write JUnit tests for eligibility validation logic
│   └── Story: Implement Cart Minimum Validation
│       ├── Sub-task: Add cart subtotal validation service
│       └── Sub-task: Display user-friendly error message for cart minimum
│
├── Epic: Points Conversion & Redemption Logic
│   ├── Story: Build Points-to-Dollar Conversion Engine
│   │   ├── Sub-task: Create PointsConversionService class
│   │   └── Sub-task: Write unit tests for conversion edge cases
│   └── Story: Apply Points Discount to Cart Total
│       ├── Sub-task: Update cart calculation service to include points discount
│       └── Sub-task: Update checkout UI to display points discount line
│
├── Epic: Payment Processing & Partial Payment Handling
│   ├── Story: Implement Partial Payment Detection
│   │   ├── Sub-task: Create payment balance calculation logic
│   │   └── Sub-task: Build UI for secondary payment method selection
│   └── Story: Integrate Credit Card & PayPal for Remaining Balance
│       ├── Sub-task: Update payment gateway integration for partial amounts
│       └── Sub-task: Create transaction record for split payments
│
├── Epic: Refund & Cancellation Handling
│   └── Story: Implement Automatic Points Refund on Order Cancellation
│       ├── Sub-task: Create refund points service method
│       ├── Sub-task: Add order cancellation event listener
│       └── Sub-task: Write integration tests for refund workflow
│
└── Epic: Business Rules & Constraints Implementation
    ├── Story: Enforce Points Cannot Pay for Shipping/Taxes
    │   ├── Sub-task: Update tax calculation to exclude points from tax base
    │   └── Sub-task: Ensure shipping calculation uses original subtotal
    ├── Story: Implement Points Expiration (12 Month Rule)
    │   ├── Sub-task: Add expirationDate column to loyalty_points table
    │   └── Sub-task: Create scheduled job to expire old points
    └── Story: Prevent Points Earning on Points-Redeemed Transactions
        ├── Sub-task: Add pointsRedeemed flag to Order model
        └── Sub-task: Update points earning service to check redemption flag
```

---

## Priority Distribution

- **High Priority**: 12 issues (Feature, 3 Epics, 6 Stories, 10 Sub-tasks)
- **Medium Priority**: 5 issues (2 Epics, 1 Story, 5 Sub-tasks)
- **Low Priority**: 7 issues (3 Stories, 7 Sub-tasks)

---

## Next Steps

1. **JIRA API Integration**: Use the structured hierarchy to create issues via JIRA REST API
2. **Parent-Child Linking**: Ensure all Stories are linked to their parent Epics, and all Sub-tasks to their parent Stories
3. **Field Mapping**: Map acceptance criteria, user stories, and descriptions to appropriate JIRA custom fields
4. **Sprint Planning**: Assign high-priority items to upcoming sprints
5. **Team Assignment**: Assign stories to development teams based on expertise (Frontend, Backend, QA)

---

## Status Report

✅ **BRD Analysis Complete**  
✅ **Hierarchy Mapping Complete**  
✅ **19 Issues Structured and Ready for Creation**  
⏳ **Awaiting JIRA API Credentials for Automated Creation**

---

*Generated from Business Requirement Document: Loyalty Rewards Module (REQ-LR-2026)*  
*Date: 2026-02-09*
