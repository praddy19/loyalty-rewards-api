# Test Case Document
## E-Commerce Checkout Enhancements - Loyalty Rewards Module

**Project:** ECOM  
**Feature:** Smart Loyalty Point Redemption  
**Priority:** High  
**Labels:** loyalty, checkout, enhancement, REQ-LR-2026  
**Version:** 1.0  
**Date:** 2024  

---

## Table of Contents
1. [Epic 1: Loyalty Points Eligibility & Validation](#epic-1-loyalty-points-eligibility--validation)
2. [Epic 2: Points Conversion & Redemption Logic](#epic-2-points-conversion--redemption-logic)
3. [Epic 3: Payment Processing & Partial Payment Handling](#epic-3-payment-processing--partial-payment-handling)
4. [Epic 4: Refund & Cancellation Handling](#epic-4-refund--cancellation-handling)
5. [Epic 5: Business Rules & Constraints Implementation](#epic-5-business-rules--constraints-implementation)
6. [Test Summary & Traceability Matrix](#test-summary--traceability-matrix)

---

## Epic 1: Loyalty Points Eligibility & Validation

### Story 1.1: User Login & Points Balance Check

#### TC-LR-001: Verify Redeem Points Button Visibility for Logged-In User with Sufficient Points
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 1.1 - AC1, AC2, AC3

**Pre-conditions:**
- User is registered in the system
- User has at least 500 loyalty points in their account
- User is on the checkout page

**Test Steps:**
1. Navigate to the login page
2. Enter valid credentials (username and password)
3. Click "Login" button
4. Navigate to the checkout page
5. Observe the loyalty rewards section

**Expected Results:**
- User is successfully logged in
- "Redeem Points" button is visible on the checkout page
- Current points balance is displayed accurately (e.g., "Available Points: 1,500")
- Points balance matches the user's actual balance in the system

**Post-conditions:**
- User remains logged in
- Points balance is not modified

---

#### TC-LR-002: Verify Redeem Points Button is Hidden for Anonymous Users
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 1.1 - AC1

**Pre-conditions:**
- User is not logged in (anonymous session)
- User is on the checkout page

**Test Steps:**
1. Open the application in a new browser/incognito window
2. Add items to cart without logging in
3. Navigate to the checkout page
4. Observe the loyalty rewards section

**Expected Results:**
- "Redeem Points" button is not visible
- No loyalty points balance is displayed
- User sees a message like "Login to redeem loyalty points" or similar prompt

**Post-conditions:**
- User remains in anonymous state

---

#### TC-LR-003: Verify Redeem Points Button is Hidden for Users with Less Than 500 Points
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 1.1 - AC2

**Pre-conditions:**
- User is registered and logged in
- User has less than 500 loyalty points (e.g., 250 points)
- User is on the checkout page

**Test Steps:**
1. Login with a user account having < 500 points
2. Navigate to the checkout page
3. Observe the loyalty rewards section

**Expected Results:**
- "Redeem Points" button is not visible/disabled
- Current points balance is displayed (e.g., "Available Points: 250")
- User sees a message: "Minimum 500 points required to redeem"

**Post-conditions:**
- User remains logged in
- Points balance unchanged

---

#### TC-LR-004: Verify Real-Time Points Balance Check on Page Load
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 1.1 - AC4

**Pre-conditions:**
- User is logged in with 600 points
- User is on the checkout page

**Test Steps:**
1. Note the current points balance displayed
2. In a separate session/admin panel, manually adjust user's points to 400
3. Refresh the checkout page
4. Observe the points balance and button visibility

**Expected Results:**
- Points balance updates to 400 on page refresh
- "Redeem Points" button becomes hidden/disabled
- Real-time balance is fetched from the API (verify via network logs)

**Post-conditions:**
- Updated balance is reflected

---

#### TC-LR-005: Verify API Endpoint GET /api/loyalty/balance Returns Correct Balance
**Priority:** High  
**Type:** API Test  
**Requirement ID:** Subtask - API endpoint for loyalty balance

**Pre-conditions:**
- User is authenticated with valid JWT token
- User has 1,200 loyalty points

**Test Steps:**
1. Send GET request to `/api/loyalty/balance` with valid authentication token
2. Verify response status code
3. Verify response body structure
4. Verify points balance value

**Expected Results:**
- Status code: 200 OK
- Response body contains: `{"userId": "12345", "balance": 1200, "currency": "points"}`
- Balance value matches database record

**Post-conditions:**
- No data modification occurs

---

#### TC-LR-006: Verify API Returns 401 for Unauthenticated Request
**Priority:** Medium  
**Type:** Negative API Test  
**Requirement ID:** Subtask - API endpoint security

**Pre-conditions:**
- No authentication token provided

**Test Steps:**
1. Send GET request to `/api/loyalty/balance` without authentication token
2. Verify response status code
3. Verify error message

**Expected Results:**
- Status code: 401 Unauthorized
- Response body: `{"error": "Authentication required"}`

**Post-conditions:**
- No data is exposed

---

### Story 1.2: Cart Minimum Validation

#### TC-LR-007: Verify Points Redemption is Blocked When Cart Subtotal < $20.00
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 1.2 - AC1

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $15.00 (before taxes/shipping)
- User is on the checkout page

**Test Steps:**
1. Add items totaling $15.00 to cart
2. Navigate to checkout page
3. Attempt to click "Redeem Points" button
4. Observe system response

**Expected Results:**
- "Redeem Points" button is disabled or shows warning
- Error message displayed: "Cart minimum of $20.00 required to redeem points."
- Points redemption is not processed
- User cannot proceed with points redemption

**Post-conditions:**
- Cart remains unchanged
- Points balance unchanged

---

#### TC-LR-008: Verify Points Redemption is Allowed When Cart Subtotal = $20.00 (Boundary)
**Priority:** High  
**Type:** Boundary Test  
**Requirement ID:** Story 1.2 - AC1

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is exactly $20.00
- User is on the checkout page

**Test Steps:**
1. Add items totaling exactly $20.00 to cart
2. Navigate to checkout page
3. Click "Redeem Points" button
4. Enter points to redeem (e.g., 500 points)

**Expected Results:**
- "Redeem Points" button is enabled
- No error message is displayed
- Points redemption interface is accessible
- User can proceed with redemption

**Post-conditions:**
- User can continue to redemption flow

---

#### TC-LR-009: Verify Points Redemption is Allowed When Cart Subtotal > $20.00
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 1.2 - AC1

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $50.00
- User is on the checkout page

**Test Steps:**
1. Add items totaling $50.00 to cart
2. Navigate to checkout page
3. Click "Redeem Points" button
4. Enter points to redeem

**Expected Results:**
- "Redeem Points" button is enabled
- No error message is displayed
- Points redemption proceeds normally

**Post-conditions:**
- Redemption flow continues

---

#### TC-LR-010: Verify Real-Time Validation as Cart Items Change
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 1.2 - AC4

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $25.00
- User is on the checkout page

**Test Steps:**
1. Verify "Redeem Points" button is enabled
2. Remove items from cart to bring subtotal to $18.00
3. Observe button state without page refresh
4. Add items back to bring subtotal to $22.00
5. Observe button state

**Expected Results:**
- Initially, button is enabled (cart = $25.00)
- After removal (cart = $18.00), button becomes disabled with error message
- After adding items (cart = $22.00), button becomes enabled again
- Validation occurs in real-time without page refresh

**Post-conditions:**
- Cart reflects current state

---

#### TC-LR-011: Verify Validation Occurs Before Taxes and Shipping Calculation
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 1.2 - AC3

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart has items totaling $19.00 (subtotal)
- Taxes would add $2.00 (total = $21.00)
- Shipping would add $5.00 (total = $26.00)

**Test Steps:**
1. Add items totaling $19.00 to cart
2. Navigate to checkout page
3. Observe "Redeem Points" button state
4. Check if taxes/shipping are considered in validation

**Expected Results:**
- "Redeem Points" button is disabled
- Error message: "Cart minimum of $20.00 required to redeem points."
- Validation is based on subtotal ($19.00), not total with taxes/shipping ($26.00)

**Post-conditions:**
- Validation logic confirmed to use subtotal only

---

## Epic 2: Points Conversion & Redemption Logic

### Story 2.1: Points-to-Dollar Conversion Engine

#### TC-LR-012: Verify Conversion Rate of 100 Points = $1.00
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 2.1 - AC1

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $50.00
- User is on the checkout page

**Test Steps:**
1. Click "Redeem Points" button
2. Enter 1,000 points to redeem
3. Click "Apply" button
4. Observe the discount amount

**Expected Results:**
- System calculates discount as $10.00 (1,000 points / 100 = $10.00)
- Discount is displayed as "Loyalty Points Discount: -$10.00"
- Cart total is reduced by $10.00

**Post-conditions:**
- Points are marked as pending redemption
- Cart reflects the discount

---

#### TC-LR-013: Verify Fractional Points Handling (Round Down to Nearest Cent)
**Priority:** Medium  
**Type:** Edge Case  
**Requirement ID:** Story 2.1 - AC2

**Pre-conditions:**
- User is logged in with 1,055 points
- Cart subtotal is $30.00

**Test Steps:**
1. Click "Redeem Points" button
2. Enter 1,055 points to redeem
3. Click "Apply" button
4. Observe the discount amount

**Expected Results:**
- System calculates discount as $10.55 (1,055 / 100 = 10.55)
- Discount is displayed as "Loyalty Points Discount: -$10.55"
- No rounding errors occur

**Post-conditions:**
- Discount is accurately applied

---

#### TC-LR-014: Verify Maximum Redemption of 5,000 Points is Enforced
**Priority:** High  
**Type:** Boundary Test  
**Requirement ID:** Story 2.1 - AC3

**Pre-conditions:**
- User is logged in with 10,000 points
- Cart subtotal is $100.00

**Test Steps:**
1. Click "Redeem Points" button
2. Enter 5,000 points to redeem
3. Click "Apply" button
4. Observe the result

**Expected Results:**
- System accepts 5,000 points
- Discount applied: $50.00
- No error message is displayed

**Post-conditions:**
- 5,000 points are marked for redemption

---

#### TC-LR-015: Verify System Rejects Redemption Exceeding 5,000 Points
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 2.1 - AC3

**Pre-conditions:**
- User is logged in with 10,000 points
- Cart subtotal is $100.00

**Test Steps:**
1. Click "Redeem Points" button
2. Enter 5,001 points to redeem
3. Click "Apply" button
4. Observe the result

**Expected Results:**
- Error message: "Maximum 5,000 points ($50.00) can be redeemed per transaction."
- Redemption is not processed
- Cart total remains unchanged

**Post-conditions:**
- No points are deducted

---

#### TC-LR-016: Verify User Cannot Redeem More Points Than Available Balance
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 2.1 - AC4

**Pre-conditions:**
- User is logged in with 800 points
- Cart subtotal is $50.00

**Test Steps:**
1. Click "Redeem Points" button
2. Enter 1,000 points to redeem
3. Click "Apply" button
4. Observe the result

**Expected Results:**
- Error message: "Insufficient points balance. You have 800 points available."
- Redemption is not processed
- Cart total remains unchanged

**Post-conditions:**
- Points balance unchanged

---

#### TC-LR-017: Verify Redemption of Exactly Available Balance
**Priority:** Medium  
**Type:** Boundary Test  
**Requirement ID:** Story 2.1 - AC4

**Pre-conditions:**
- User is logged in with exactly 1,500 points
- Cart subtotal is $50.00

**Test Steps:**
1. Click "Redeem Points" button
2. Enter 1,500 points to redeem
3. Click "Apply" button
4. Observe the result

**Expected Results:**
- System accepts 1,500 points
- Discount applied: $15.00
- Points balance becomes 0
- No error message

**Post-conditions:**
- All points are marked for redemption
- Balance = 0

---

#### TC-LR-018: Verify Redemption of 0 Points is Rejected
**Priority:** Low  
**Type:** Edge Case  
**Requirement ID:** Story 2.1 - Validation

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $50.00

**Test Steps:**
1. Click "Redeem Points" button
2. Enter 0 points to redeem
3. Click "Apply" button
4. Observe the result

**Expected Results:**
- Error message: "Please enter a valid number of points (minimum 100)."
- No redemption is processed

**Post-conditions:**
- Points balance unchanged

---

#### TC-LR-019: Verify Redemption of Negative Points is Rejected
**Priority:** Low  
**Type:** Negative  
**Requirement ID:** Story 2.1 - Validation

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $50.00

**Test Steps:**
1. Click "Redeem Points" button
2. Enter -500 points to redeem
3. Click "Apply" button
4. Observe the result

**Expected Results:**
- Error message: "Please enter a valid positive number of points."
- No redemption is processed

**Post-conditions:**
- Points balance unchanged

---

### Story 2.2: Apply Points Discount to Cart Total

#### TC-LR-020: Verify Discount Line Item Appears in Cart Summary
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 2.2 - AC1, AC2

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $60.00
- User has redeemed 1,500 points

**Test Steps:**
1. Redeem 1,500 points ($15.00 discount)
2. Observe the cart summary section
3. Verify the discount line item

**Expected Results:**
- A new line item appears labeled "Loyalty Points Discount"
- Discount amount is displayed as "-$15.00"
- Line item appears between subtotal and total

**Post-conditions:**
- Cart summary is updated

---

#### TC-LR-021: Verify Discount is Subtracted from Subtotal (Not Taxes/Shipping)
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 2.2 - AC3

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $50.00
- Tax rate is 10% ($5.00)
- Shipping is $10.00
- User redeems 1,000 points ($10.00 discount)

**Test Steps:**
1. Redeem 1,000 points
2. Observe the order breakdown
3. Verify calculation logic

**Expected Results:**
- Subtotal: $50.00
- Loyalty Points Discount: -$10.00
- Adjusted Subtotal: $40.00
- Tax (10% of $40.00): $4.00
- Shipping: $10.00
- **Order Total: $54.00**
- Discount does NOT reduce shipping or tax directly

**Post-conditions:**
- Correct total is calculated

---

#### TC-LR-022: Verify Order Total Reflects Discount Accurately
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 2.2 - AC4

**Pre-conditions:**
- User is logged in with 3,000 points
- Cart subtotal is $80.00
- User redeems 2,000 points ($20.00 discount)

**Test Steps:**
1. Redeem 2,000 points
2. Observe the final order total
3. Verify calculation

**Expected Results:**
- Original subtotal: $80.00
- Discount: -$20.00
- New subtotal: $60.00
- Order total reflects the $20.00 reduction

**Post-conditions:**
- Accurate total is displayed

---

#### TC-LR-023: Verify Discount Removal When User Cancels Redemption
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 2.2 - User Flow

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $50.00
- User has redeemed 1,000 points ($10.00 discount)

**Test Steps:**
1. Observe discount applied: -$10.00
2. Click "Remove Points" or "Cancel Redemption" button
3. Observe cart summary

**Expected Results:**
- "Loyalty Points Discount" line item is removed
- Cart total returns to original amount ($50.00 + taxes + shipping)
- Points are returned to available balance

**Post-conditions:**
- Points balance restored
- Cart total reverts

---

## Epic 3: Payment Processing & Partial Payment Handling

### Story 3.1: Partial Payment Detection

#### TC-LR-024: Verify System Detects When Points Don't Cover Full Order Total
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 3.1 - AC1

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $50.00
- User redeems 2,000 points ($20.00 discount)
- Order total after discount is $35.00 (including taxes/shipping)

**Test Steps:**
1. Redeem 2,000 points
2. Observe the checkout page
3. Check for remaining balance notification

**Expected Results:**
- System calculates remaining balance: $35.00
- Message displayed: "Remaining Balance: $35.00"
- Secondary payment method selection appears
- "Complete Order" button is disabled until payment method selected

**Post-conditions:**
- User is prompted for additional payment

---

#### TC-LR-025: Verify Remaining Amount is Clearly Displayed
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 3.1 - AC2

**Pre-conditions:**
- User is logged in with 1,500 points
- Cart subtotal is $60.00
- User redeems 1,500 points ($15.00 discount)
- Order total after discount is $50.00

**Test Steps:**
1. Redeem 1,500 points
2. Observe the payment section
3. Verify remaining balance display

**Expected Results:**
- Remaining balance is prominently displayed: "Remaining Balance: $50.00"
- Display is clear and easy to locate
- Amount is highlighted or in bold text

**Post-conditions:**
- User is aware of remaining amount

---

#### TC-LR-026: Verify Secondary Payment Method Selection is Enabled
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 3.1 - AC3

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $40.00
- User redeems 1,000 points ($10.00 discount)
- Remaining balance is $35.00

**Test Steps:**
1. Redeem 1,000 points
2. Observe payment method options
3. Verify available payment methods

**Expected Results:**
- Credit Card option is available and selectable
- PayPal option is available and selectable
- Radio buttons or selection UI is enabled
- User can select one payment method

**Post-conditions:**
- Payment method selection is ready

---

#### TC-LR-027: Verify Checkout Button is Disabled Until Payment Method Selected
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 3.1 - AC4

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $40.00
- User redeems 1,000 points ($10.00 discount)
- Remaining balance is $35.00
- No payment method selected

**Test Steps:**
1. Redeem 1,000 points
2. Do NOT select any payment method
3. Attempt to click "Complete Order" button
4. Observe button state

**Expected Results:**
- "Complete Order" button is disabled/grayed out
- Tooltip or message: "Please select a payment method for the remaining balance."
- Order cannot be submitted

**Post-conditions:**
- Order is not processed

---

#### TC-LR-028: Verify Checkout Button is Enabled After Payment Method Selection
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 3.1 - AC4

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $40.00
- User redeems 1,000 points ($10.00 discount)
- Remaining balance is $35.00

**Test Steps:**
1. Redeem 1,000 points
2. Select "Credit Card" as payment method
3. Observe "Complete Order" button state

**Expected Results:**
- "Complete Order" button becomes enabled
- User can proceed to complete the order

**Post-conditions:**
- Order can be submitted

---

### Story 3.2: Credit Card & PayPal Integration for Remaining Balance

#### TC-LR-029: Verify Credit Card Payment Processes Remaining Amount
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 3.2 - AC1

**Pre-conditions:**
- User is logged in with 1,500 points
- Cart subtotal is $60.00
- User redeems 1,500 points ($15.00 discount)
- Remaining balance is $50.00
- User selects "Credit Card" payment method

**Test Steps:**
1. Redeem 1,500 points
2. Select "Credit Card" as payment method
3. Enter valid credit card details
4. Click "Complete Order" button
5. Verify payment gateway request

**Expected Results:**
- Payment gateway (e.g., Stripe) is called with amount = $50.00
- Payment is processed successfully
- Order status is set to "Completed"
- User receives order confirmation

**Post-conditions:**
- Order is created
- 1,500 points are deducted from user's balance
- $50.00 is charged to credit card

---

#### TC-LR-030: Verify PayPal Payment Processes Remaining Amount
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 3.2 - AC2

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $70.00
- User redeems 2,000 points ($20.00 discount)
- Remaining balance is $55.00
- User selects "PayPal" payment method

**Test Steps:**
1. Redeem 2,000 points
2. Select "PayPal" as payment method
3. Click "Complete Order" button
4. Complete PayPal authentication flow
5. Verify payment gateway request

**Expected Results:**
- PayPal gateway is called with amount = $55.00
- Payment is processed successfully
- Order status is set to "Completed"
- User receives order confirmation

**Post-conditions:**
- Order is created
- 2,000 points are deducted from user's balance
- $55.00 is charged via PayPal

---

#### TC-LR-031: Verify Transaction Record Shows Split Payment
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 3.2 - AC3

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $50.00
- User redeems 1,000 points ($10.00 discount)
- Remaining balance is $45.00
- User pays remaining with Credit Card

**Test Steps:**
1. Complete order with points + credit card
2. Access order details in admin panel or user account
3. Verify transaction record fields

**Expected Results:**
- Order record contains:
  - `pointsUsed: 1000`
  - `pointsDiscount: $10.00`
  - `secondaryPaymentMethod: "Credit Card"`
  - `secondaryPaymentAmount: $45.00`
- Transaction history shows both payment methods

**Post-conditions:**
- Complete transaction record is stored

---

#### TC-LR-032: Verify Receipt Displays Both Payment Methods
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 3.2 - AC4

**Pre-conditions:**
- User has completed an order using 1,500 points + $35.00 via PayPal

**Test Steps:**
1. Complete order with split payment
2. View order confirmation email or receipt page
3. Verify payment breakdown

**Expected Results:**
- Receipt shows:
  - "Loyalty Points: 1,500 points ($15.00)"
  - "PayPal: $35.00"
  - "Total Paid: $50.00"
- Both payment methods are clearly listed

**Post-conditions:**
- User has clear payment record

---

#### TC-LR-033: Verify Payment Fails Gracefully When Credit Card is Declined
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 3.2 - Error Handling

**Pre-conditions:**
- User is logged in with 1,000 points
- Cart subtotal is $50.00
- User redeems 1,000 points ($10.00 discount)
- Remaining balance is $45.00
- User enters invalid/declined credit card

**Test Steps:**
1. Redeem 1,000 points
2. Select "Credit Card" as payment method
3. Enter invalid credit card details
4. Click "Complete Order" button
5. Observe system response

**Expected Results:**
- Payment gateway returns error
- Error message displayed: "Payment failed. Please check your card details."
- Order is NOT created
- Points are NOT deducted (remain at 1,000)
- User can retry payment

**Post-conditions:**
- No order is created
- Points balance unchanged

---

#### TC-LR-034: Verify Payment Fails Gracefully When PayPal Authentication Fails
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 3.2 - Error Handling

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $60.00
- User redeems 2,000 points ($20.00 discount)
- Remaining balance is $45.00
- User selects PayPal but cancels authentication

**Test Steps:**
1. Redeem 2,000 points
2. Select "PayPal" as payment method
3. Click "Complete Order" button
4. Cancel PayPal authentication popup
5. Observe system response

**Expected Results:**
- Error message: "PayPal payment was canceled. Please try again."
- Order is NOT created
- Points are NOT deducted
- User is returned to checkout page

**Post-conditions:**
- No order is created
- Points balance unchanged

---

## Epic 4: Refund & Cancellation Handling

### Story 4.1: Automatic Points Refund on Order Cancellation

#### TC-LR-035: Verify Points Refund Triggers on Order Cancellation
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 4.1 - AC1

**Pre-conditions:**
- User has completed an order using 1,500 points
- Order status is "Completed"
- User's current points balance is 500

**Test Steps:**
1. User or admin cancels the order
2. Order status changes to "Canceled"
3. Wait for refund processing (up to 24 hours)
4. Check user's points balance
5. Check points transaction history

**Expected Results:**
- Order status is updated to "Canceled"
- Points refund is triggered automatically
- User's points balance increases by 1,500 (becomes 2,000)
- Refund completes within 24 hours

**Post-conditions:**
- Points are restored to user's account

---

#### TC-LR-036: Verify Refund Completes Within 24 Hours
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 4.1 - AC2

**Pre-conditions:**
- User has canceled an order that used 2,000 points
- Cancellation timestamp is recorded

**Test Steps:**
1. Note the cancellation timestamp
2. Monitor points balance at intervals (1 hour, 6 hours, 12 hours, 24 hours)
3. Verify refund completion time

**Expected Results:**
- Points are refunded within 24 hours of cancellation
- Refund timestamp is logged
- Time difference between cancellation and refund is ≤ 24 hours

**Post-conditions:**
- Refund is completed within SLA

---

#### TC-LR-037: Verify Transaction History Shows Refund Entry
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 4.1 - AC4

**Pre-conditions:**
- User has canceled an order that used 1,000 points
- Points refund has been processed

**Test Steps:**
1. Navigate to user's loyalty points transaction history
2. Locate the refund entry
3. Verify entry details

**Expected Results:**
- Transaction history contains a new entry:
  - Type: "Refund"
  - Points: +1,000
  - Reason: "Order #12345 Canceled"
  - Date: [Refund date]
- Entry is clearly distinguishable from other transactions

**Post-conditions:**
- Complete audit trail exists

---

#### TC-LR-038: Verify User Receives Notification of Points Refund
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 4.1 - AC3 (implied)

**Pre-conditions:**
- User has canceled an order that used 1,500 points
- Points refund has been processed

**Test Steps:**
1. Cancel order
2. Wait for refund processing
3. Check user's email inbox
4. Check in-app notifications

**Expected Results:**
- User receives email notification:
  - Subject: "Loyalty Points Refunded - Order #12345"
  - Body: "Your 1,500 loyalty points have been refunded due to order cancellation."
- In-app notification appears with same message

**Post-conditions:**
- User is informed of refund

---

#### TC-LR-039: Verify Partial Refund When Order is Partially Canceled
**Priority:** Medium  
**Type:** Edge Case  
**Requirement ID:** Story 4.1 - AC4 (partial refunds)

**Pre-conditions:**
- User has completed an order with 3 items totaling $60.00
- User redeemed 2,000 points ($20.00 discount)
- User cancels 1 item worth $20.00 (1/3 of order)

**Test Steps:**
1. Cancel one item from the order
2. Calculate proportional points refund
3. Verify points balance

**Expected Results:**
- System calculates proportional refund: 2,000 × (20/60) = 667 points
- User's points balance increases by 667 points
- Transaction history shows partial refund entry

**Post-conditions:**
- Partial refund is processed correctly

---

#### TC-LR-040: Verify No Refund for Orders Completed Without Points
**Priority:** Low  
**Type:** Negative  
**Requirement ID:** Story 4.1 - Validation

**Pre-conditions:**
- User has completed an order without using any points
- Order is canceled

**Test Steps:**
1. Cancel the order
2. Check user's points balance
3. Check transaction history

**Expected Results:**
- No points refund is triggered (pointsUsed = 0)
- Points balance remains unchanged
- No refund entry in transaction history

**Post-conditions:**
- No unnecessary refund processing

---

## Epic 5: Business Rules & Constraints Implementation

### Story 5.1: Points Cannot Pay for Shipping/Taxes

#### TC-LR-041: Verify Points Discount Only Reduces Product Subtotal
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 5.1 - AC1

**Pre-conditions:**
- User is logged in with 3,000 points
- Cart has items totaling $50.00 (subtotal)
- Tax rate is 10% ($5.00)
- Shipping is $10.00
- User redeems 2,000 points ($20.00 discount)

**Test Steps:**
1. Redeem 2,000 points
2. Observe order breakdown
3. Verify calculation logic

**Expected Results:**
- Original Subtotal: $50.00
- Loyalty Points Discount: -$20.00
- **Adjusted Subtotal: $30.00**
- Tax (10% of $30.00): $3.00
- Shipping: $10.00
- **Order Total: $43.00**
- Points discount is applied ONLY to product subtotal
- Shipping fee remains $10.00 (not reduced)

**Post-conditions:**
- Correct calculation is applied

---

#### TC-LR-042: Verify Shipping Fees are Calculated on Original Subtotal
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 5.1 - AC2

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $100.00
- Shipping is calculated as 10% of subtotal = $10.00
- User redeems 2,000 points ($20.00 discount)

**Test Steps:**
1. Note shipping fee before redemption: $10.00
2. Redeem 2,000 points
3. Observe shipping fee after redemption

**Expected Results:**
- Shipping fee remains $10.00 (based on original $100.00 subtotal)
- Shipping is NOT recalculated based on discounted subtotal ($80.00)
- Order breakdown clearly shows this

**Post-conditions:**
- Shipping calculation is correct

---

#### TC-LR-043: Verify Taxes are Calculated on (Subtotal - Points Discount)
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 5.1 - AC3

**Pre-conditions:**
- User is logged in with 1,500 points
- Cart subtotal is $50.00
- Tax rate is 8%
- User redeems 1,500 points ($15.00 discount)

**Test Steps:**
1. Redeem 1,500 points
2. Observe tax calculation
3. Verify tax amount

**Expected Results:**
- Original Subtotal: $50.00
- Loyalty Points Discount: -$15.00
- Adjusted Subtotal: $35.00
- **Tax (8% of $35.00): $2.80**
- Tax is calculated on the discounted subtotal, not the original

**Post-conditions:**
- Tax calculation is correct

---

#### TC-LR-044: Verify Order Breakdown Clearly Shows Separation
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 5.1 - AC4

**Pre-conditions:**
- User is logged in with 2,500 points
- Cart subtotal is $60.00
- Tax is 10%
- Shipping is $12.00
- User redeems 2,500 points ($25.00 discount)

**Test Steps:**
1. Redeem 2,500 points
2. View order summary/breakdown
3. Verify line items and clarity

**Expected Results:**
- Order breakdown displays:
  ```
  Subtotal:                    $60.00
  Loyalty Points Discount:    -$25.00
  Adjusted Subtotal:           $35.00
  Tax (10%):                    $3.50
  Shipping:                    $12.00
  ─────────────────────────────────
  Order Total:                 $50.50
  ```
- Each line item is clearly labeled
- User can understand the calculation

**Post-conditions:**
- Order breakdown is transparent

---

### Story 5.2: Points Expiration (12 Month Rule)

#### TC-LR-045: Verify Points Have Expiration Date Set to Earned Date + 12 Months
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 5.2 - AC1

**Pre-conditions:**
- User earns 500 points on January 1, 2024

**Test Steps:**
1. Award 500 points to user
2. Check database record for the points entry
3. Verify expirationDate field

**Expected Results:**
- Points record contains:
  - `earnedDate: 2024-01-01`
  - `expirationDate: 2025-01-01` (earnedDate + 12 months)
- Expiration date is automatically set

**Post-conditions:**
- Expiration date is recorded

---

#### TC-LR-046: Verify Expired Points are Excluded from Balance Calculations
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 5.2 - AC2

**Pre-conditions:**
- User has 1,000 points earned on Jan 1, 2023 (expired on Jan 1, 2024)
- User has 500 points earned on Jun 1, 2024 (expires Jun 1, 2025)
- Current date is Feb 1, 2024

**Test Steps:**
1. Check user's displayed points balance
2. Verify API response for GET /api/loyalty/balance
3. Verify database query logic

**Expected Results:**
- Displayed balance: 500 points (only non-expired points)
- Expired 1,000 points are NOT included in balance
- API response: `{"balance": 500}`

**Post-conditions:**
- Only valid points are counted

---

#### TC-LR-047: Verify Users See Expiration Dates in Points History
**Priority:** Low  
**Type:** Positive  
**Requirement ID:** Story 5.2 - AC3

**Pre-conditions:**
- User has multiple points transactions with different expiration dates

**Test Steps:**
1. Navigate to user's loyalty points history page
2. Observe the transaction list
3. Verify expiration date display

**Expected Results:**
- Each points entry shows:
  - Points amount
  - Earned date
  - Expiration date
  - Status (Active/Expired)
- User can see when points will expire

**Post-conditions:**
- User is informed of expiration dates

---

#### TC-LR-048: Verify Scheduled Job Marks Expired Points Daily
**Priority:** Medium  
**Type:** Positive  
**Requirement ID:** Story 5.2 - AC4

**Pre-conditions:**
- Scheduled job is configured to run daily at midnight
- Database has points with expirationDate = today

**Test Steps:**
1. Set system date to the expiration date of test points
2. Wait for scheduled job to run (or trigger manually)
3. Check points status in database
4. Verify job execution logs

**Expected Results:**
- Scheduled job executes successfully
- Points with expirationDate ≤ current_date are marked as "Expired"
- Job logs show: "Expired 1,500 points for 3 users"
- Expired points are excluded from balance calculations

**Post-conditions:**
- Expired points are properly marked

---

#### TC-LR-049: Verify User Cannot Redeem Expired Points
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 5.2 - AC2

**Pre-conditions:**
- User has 1,000 expired points
- User has 0 active points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout page
2. Attempt to redeem points
3. Observe system response

**Expected Results:**
- "Redeem Points" button is hidden/disabled
- Message: "You have 0 active points. (1,000 points expired)"
- User cannot redeem expired points

**Post-conditions:**
- No redemption is processed

---

### Story 5.3: No Points Earned on Points-Redeemed Transactions

#### TC-LR-050: Verify Order is Flagged When Points are Redeemed
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 5.3 - AC1

**Pre-conditions:**
- User is logged in with 2,000 points
- Cart subtotal is $50.00
- User redeems 1,000 points

**Test Steps:**
1. Complete order with points redemption
2. Check order record in database
3. Verify pointsRedeemed flag

**Expected Results:**
- Order record contains:
  - `pointsRedeemed: true`
  - `pointsUsed: 1000`
  - `pointsDiscount: $10.00`
- Flag is set correctly

**Post-conditions:**
- Order is properly flagged

---

#### TC-LR-051: Verify No Points Awarded When pointsRedeemed Flag is True
**Priority:** High  
**Type:** Negative  
**Requirement ID:** Story 5.3 - AC2, AC3

**Pre-conditions:**
- User completes an order with pointsRedeemed = true
- Order total is $50.00 (would normally earn 50 points)
- Points earning rate is 1 point per $1 spent

**Test Steps:**
1. Complete order with points redemption
2. Wait for points earning process to run
3. Check user's points balance
4. Check points transaction history

**Expected Results:**
- No new points are awarded for this order
- Points balance does not increase
- Transaction history does NOT show "Points Earned" entry for this order

**Post-conditions:**
- No points are earned

---

#### TC-LR-052: Verify User Sees Message About No Points Earned
**Priority:** Low  
**Type:** Positive  
**Requirement ID:** Story 5.3 - AC4

**Pre-conditions:**
- User has completed an order with points redemption

**Test Steps:**
1. View order confirmation page
2. Check order details in user account
3. Observe messaging

**Expected Results:**
- Message displayed: "Points not earned on this order (points were redeemed)"
- User is informed why no points were awarded

**Post-conditions:**
- User understands the policy

---

#### TC-LR-053: Verify Points ARE Earned on Orders Without Redemption
**Priority:** High  
**Type:** Positive  
**Requirement ID:** Story 5.3 - Validation

**Pre-conditions:**
- User completes an order WITHOUT redeeming points
- Order total is $50.00
- Points earning rate is 1 point per $1 spent

**Test Steps:**
1. Complete order without points redemption
2. Wait for points earning process
3. Check user's points balance
4. Check transaction history

**Expected Results:**
- User earns 50 points for the $50.00 order
- Points balance increases by 50
- Transaction history shows "Points Earned: +50" entry
- Order record has `pointsRedeemed: false`

**Post-conditions:**
- Points are earned normally

---

## Additional Edge Cases & Integration Tests

### Integration & End-to-End Tests

#### TC-LR-054: End-to-End Test - Full Points Redemption Covering Entire Order
**Priority:** High  
**Type:** Integration  
**Requirement ID:** Multiple Epics

**Pre-conditions:**
- User is logged in with 5,000 points
- Cart subtotal is $40.00
- Tax is $4.00
- Shipping is $6.00
- Total order = $50.00

**Test Steps:**
1. Redeem 5,000 points ($50.00 discount)
2. Observe order total
3. Complete order
4. Verify payment processing
5. Verify order confirmation

**Expected Results:**
- Subtotal after discount: $0.00 (but taxes/shipping still apply)
- Tax: $0.00 (calculated on $0.00 subtotal)
- Shipping: $6.00 (still charged)
- **Order Total: $6.00**
- User must pay $6.00 via Credit Card or PayPal
- Order completes successfully
- 5,000 points are deducted

**Post-conditions:**
- Order is created
- Points are deducted
- $6.00 is charged for shipping

---

#### TC-LR-055: End-to-End Test - Complete Purchase Flow with Partial Payment
**Priority:** High  
**Type:** Integration  
**Requirement ID:** Epic 2, Epic 3

**Pre-conditions:**
- User is logged in with 2,500 points
- Cart subtotal is $75.00
- Tax is 10% ($7.50)
- Shipping is $10.00
- Total = $92.50

**Test Steps:**
1. Redeem 2,500 points ($25.00 discount)
2. Adjusted subtotal: $50.00
3. Tax on $50.00: $5.00
4. Shipping: $10.00
5. New total: $65.00
6. Select PayPal for remaining $65.00
7. Complete PayPal payment
8. Verify order creation

**Expected Results:**
- Order is created successfully
- Order record shows:
  - pointsUsed: 2,500
  - pointsDiscount: $25.00
  - secondaryPaymentMethod: "PayPal"
  - secondaryPaymentAmount: $65.00
- User's points balance is reduced by 2,500
- PayPal is charged $65.00
- User receives order confirmation
- Receipt shows both payment methods

**Post-conditions:**
- Complete order is created
- Points are deducted
- Payment is processed

---

#### TC-LR-056: End-to-End Test - Order Cancellation and Points Refund
**Priority:** High  
**Type:** Integration  
**Requirement ID:** Epic 4

**Pre-conditions:**
- User has completed an order using 3,000 points + $40.00 credit card
- Order ID is #12345
- User's current points balance is 1,000

**Test Steps:**
1. User or admin cancels order #12345
2. System changes order status to "Canceled"
3. Wait up to 24 hours for refund processing
4. Check user's points balance
5. Check transaction history
6. Check email notifications

**Expected Results:**
- Order status: "Canceled"
- Points refund is triggered
- User's points balance increases from 1,000 to 4,000 (refund of 3,000)
- Transaction history shows: "Refund: +3,000 points (Order #12345 Canceled)"
- User receives email notification of refund
- Refund completes within 24 hours

**Post-conditions:**
- Points are restored
- User is notified

---

### Security & Performance Tests

#### TC-LR-057: Security Test - Verify Points Cannot Be Manipulated via API
**Priority:** High  
**Type:** Security  
**Requirement ID:** General Security

**Pre-conditions:**
- User is logged in with 1,000 points
- User has access to browser developer tools

**Test Steps:**
1. Attempt to modify points balance via browser console
2. Attempt to send modified API request with inflated points value
3. Attempt to redeem more points than available by manipulating request payload
4. Observe system response

**Expected Results:**
- All manipulation attempts are rejected
- Server-side validation prevents unauthorized changes
- Error: "Invalid request" or "Insufficient points"
- User's actual balance is used, not client-provided value

**Post-conditions:**
- No unauthorized changes occur

---

#### TC-LR-058: Concurrency Test - Verify Points Balance Consistency with Simultaneous Redemptions
**Priority:** Medium  
**Type:** Performance/Concurrency  
**Requirement ID:** General Data Integrity

**Pre-conditions:**
- User is logged in with 2,000 points
- User opens checkout in two different browser tabs

**Test Steps:**
1. In Tab 1: Attempt to redeem 1,500 points
2. In Tab 2: Simultaneously attempt to redeem 1,500 points
3. Submit both redemptions at the same time
4. Observe system behavior

**Expected Results:**
- Only ONE redemption succeeds (first one processed)
- Second redemption fails with error: "Insufficient points balance"
- User's points balance is 500 (2,000 - 1,500)
- No race condition or double-spending occurs
- Database locking prevents concurrent modifications

**Post-conditions:**
- Data integrity is maintained

---

#### TC-LR-059: Performance Test - Verify Points Balance API Response Time
**Priority:** Low  
**Type:** Performance  
**Requirement ID:** General Performance

**Pre-conditions:**
- System is under normal load
- User is authenticated

**Test Steps:**
1. Send GET request to `/api/loyalty/balance`
2. Measure response time
3. Repeat 100 times
4. Calculate average response time

**Expected Results:**
- Average response time < 200ms
- 95th percentile < 500ms
- No timeouts or errors

**Post-conditions:**
- Performance baseline is established

---

### Accessibility & Usability Tests

#### TC-LR-060: Accessibility Test - Verify Screen Reader Compatibility
**Priority:** Low  
**Type:** Accessibility  
**Requirement ID:** General Accessibility

**Pre-conditions:**
- User is logged in with 1,500 points
- Screen reader software is enabled (e.g., JAWS, NVDA)

**Test Steps:**
1. Navigate to checkout page using keyboard only
2. Use screen reader to read loyalty points section
3. Attempt to redeem points using keyboard only
4. Verify all elements are accessible

**Expected Results:**
- All elements have proper ARIA labels
- Screen reader announces: "Available points: 1,500"
- "Redeem Points" button is keyboard accessible (Tab + Enter)
- Error messages are announced by screen reader
- User can complete redemption without mouse

**Post-conditions:**
- Feature is accessible to users with disabilities

---

## Test Summary & Traceability Matrix

### Test Coverage Summary

| Epic | Stories | Test Cases | Priority High | Priority Medium | Priority Low |
|------|---------|------------|---------------|-----------------|-------------|
| Epic 1: Eligibility & Validation | 2 | 11 | 8 | 2 | 1 |
| Epic 2: Conversion & Redemption | 2 | 12 | 8 | 3 | 1 |
| Epic 3: Payment Processing | 2 | 11 | 9 | 2 | 0 |
| Epic 4: Refund & Cancellation | 1 | 6 | 3 | 2 | 1 |
| Epic 5: Business Rules | 3 | 13 | 6 | 4 | 3 |
| Integration & E2E | - | 3 | 3 | 0 | 0 |
| Security & Performance | - | 3 | 2 | 1 | 0 |
| Accessibility | - | 1 | 0 | 0 | 1 |
| **TOTAL** | **10** | **60** | **39** | **14** | **7** |

### Test Type Distribution

- **Positive Tests:** 28 (47%)
- **Negative Tests:** 18 (30%)
- **Boundary Tests:** 6 (10%)
- **Edge Cases:** 4 (7%)
- **Integration Tests:** 3 (5%)
- **API Tests:** 2 (3%)
- **Security Tests:** 1 (2%)
- **Performance Tests:** 2 (3%)
- **Accessibility Tests:** 1 (2%)

### Traceability Matrix

| Requirement ID | Test Case IDs | Coverage |
|----------------|---------------|----------|
| Story 1.1 - User Login & Points Balance | TC-LR-001 to TC-LR-006 | 100% |
| Story 1.2 - Cart Minimum Validation | TC-LR-007 to TC-LR-011 | 100% |
| Story 2.1 - Points Conversion Engine | TC-LR-012 to TC-LR-019 | 100% |
| Story 2.2 - Apply Discount to Cart | TC-LR-020 to TC-LR-023 | 100% |
| Story 3.1 - Partial Payment Detection | TC-LR-024 to TC-LR-028 | 100% |
| Story 3.2 - Payment Integration | TC-LR-029 to TC-LR-034 | 100% |
| Story 4.1 - Points Refund | TC-LR-035 to TC-LR-040 | 100% |
| Story 5.1 - Shipping/Tax Rules | TC-LR-041 to TC-LR-044 | 100% |
| Story 5.2 - Points Expiration | TC-LR-045 to TC-LR-049 | 100% |
| Story 5.3 - No Points on Redemption | TC-LR-050 to TC-LR-053 | 100% |

### Test Execution Priority

#### P0 - Critical (Must Pass Before Release)
- TC-LR-001, TC-LR-002, TC-LR-003 (Eligibility)
- TC-LR-007, TC-LR-008, TC-LR-009 (Cart Minimum)
- TC-LR-012, TC-LR-014, TC-LR-015, TC-LR-016 (Conversion)
- TC-LR-020, TC-LR-021 (Discount Application)
- TC-LR-024, TC-LR-029, TC-LR-030 (Payment Processing)
- TC-LR-035 (Refund)
- TC-LR-041, TC-LR-043 (Tax/Shipping Rules)
- TC-LR-050, TC-LR-051 (Points Earning)

#### P1 - High Priority (Should Pass Before Release)
- All remaining High priority test cases

#### P2 - Medium Priority (Should Pass for Full Release)
- All Medium priority test cases

#### P3 - Low Priority (Nice to Have)
- All Low priority test cases

### Test Environment Requirements

**Test Data:**
- User accounts with varying points balances (0, 250, 500, 1000, 2000, 5000, 10000)
- Products with different price points ($5, $10, $20, $50, $100)
- Test payment gateway credentials (Stripe test mode, PayPal sandbox)

**Test Tools:**
- API testing: Postman, REST Assured
- UI testing: Selenium, Cypress, Playwright
- Performance testing: JMeter, k6
- Accessibility testing: axe DevTools, WAVE

**Test Environments:**
- DEV: For initial testing and debugging
- QA: For comprehensive test execution
- STAGING: For final validation before production
- PROD: For smoke testing post-deployment

### Defect Severity Criteria

**Critical:**
- Points deducted but order not created
- User charged but points not refunded on cancellation
- Security vulnerabilities allowing points manipulation

**High:**
- Incorrect discount calculation
- Payment processing failures
- Eligibility rules not enforced

**Medium:**
- UI/UX issues
- Minor calculation errors
- Performance degradation

**Low:**
- Cosmetic issues
- Non-critical messaging errors

---

## Test Execution Notes

### Pre-Test Checklist
- [ ] Test environment is set up and accessible
- [ ] Test data is prepared and loaded
- [ ] Payment gateway is configured in test mode
- [ ] Database backup is taken
- [ ] Test accounts are created and verified
- [ ] API endpoints are documented and accessible

### Post-Test Activities
- [ ] Log all defects with screenshots and steps to reproduce
- [ ] Update test case status (Pass/Fail/Blocked)
- [ ] Generate test execution report
- [ ] Conduct defect triage meeting
- [ ] Perform regression testing after bug fixes
- [ ] Document lessons learned

### Risk Assessment

**High Risk Areas:**
1. Payment processing with split payments (points + credit card/PayPal)
2. Concurrency issues with simultaneous redemptions
3. Points refund automation on order cancellation
4. Tax calculation with points discount

**Mitigation Strategies:**
- Extensive integration testing for payment flows
- Load testing with concurrent users
- Automated monitoring for refund processing
- Manual verification of tax calculations

---

**Document Version:** 1.0  
**Last Updated:** 2024  
**Prepared By:** QA Team  
**Approved By:** [Pending]  
**Next Review Date:** [TBD]  

---

## Appendix A: Test Data Templates

### User Test Accounts

| User ID | Username | Points Balance | Status |
|---------|----------|----------------|--------|
| U001 | testuser_0pts | 0 | Active |
| U002 | testuser_250pts | 250 | Active |
| U003 | testuser_500pts | 500 | Active |
| U004 | testuser_1000pts | 1,000 | Active |
| U005 | testuser_2000pts | 2,000 | Active |
| U006 | testuser_5000pts | 5,000 | Active |
| U007 | testuser_10000pts | 10,000 | Active |
| U008 | testuser_expired | 1,000 (expired) | Active |

### Product Test Data

| Product ID | Name | Price |
|------------|------|-------|
| P001 | Test Product A | $5.00 |
| P002 | Test Product B | $10.00 |
| P003 | Test Product C | $20.00 |
| P004 | Test Product D | $50.00 |
| P005 | Test Product E | $100.00 |

---

## Appendix B: API Test Examples

### Example: GET /api/loyalty/balance

**Request:**
```http
GET /api/loyalty/balance
Authorization: Bearer {jwt_token}
```

**Expected Response (200 OK):**
```json
{
  "userId": "12345",
  "balance": 1500,
  "currency": "points",
  "expiringPoints": [
    {
      "points": 500,
      "expirationDate": "2024-12-31"
    }
  ]
}
```

### Example: POST /api/loyalty/redeem

**Request:**
```http
POST /api/loyalty/redeem
Authorization: Bearer {jwt_token}
Content-Type: application/json

{
  "points": 1000,
  "orderId": "ORD-12345"
}
```

**Expected Response (200 OK):**
```json
{
  "success": true,
  "pointsRedeemed": 1000,
  "discountAmount": 10.00,
  "remainingBalance": 500
}
```

**Expected Response (400 Bad Request - Insufficient Points):**
```json
{
  "success": false,
  "error": "Insufficient points balance",
  "currentBalance": 500,
  "requestedPoints": 1000
}
```

---

**END OF TEST CASE DOCUMENT**