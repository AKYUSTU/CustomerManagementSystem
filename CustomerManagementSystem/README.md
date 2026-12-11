# Customer Management System (Java Console Application)

A console-based CRM application that manages customers and the business rules that connect
purchases, discounts, credit, loyalty points and membership categories.

## Features
- Customer CRUD with validation (ID, email, mobile; no duplicates)
- Membership discount: Regular 0%, Silver 5%, Gold 7%, Platinum 10%
- Purchase processing with credit-limit check, outstanding balance and loyalty points
- Automatic category upgrade (applies from the *next* purchase)
- Loyalty redemption (100 points = Rs.50, min 100 points, max 50% of payable amount)
- Payments, city search, top 5 customers, sorting, city/category reports (Streams)
- Deactivate / reactivate customers
- 7 custom exceptions

## Project Structure
```
src/
  Main.java                 - menu / entry point
  Customer.java             - entity
  CustomerUtility.java      - business logic
  CustomerType.java         - enum (REGULAR, SILVER, GOLD, PLATINUM)
  PaymentMode.java          - enum (CASH, UPI, CARD, CREDIT)
  *Exception.java           - custom exceptions
```

## How to Run
**IntelliJ IDEA:** open the folder, mark `src` as Sources Root, run `Main`.

**Command line:**
```
mkdir out
javac -d out src/*.java
java -cp out Main
```
Requires JDK 11 or newer.

## Business Rules
1. Discount uses the customer's *current* category.
2. Loyalty redemption is applied on the discounted amount; points are earned on the final amount paid.
3. Total purchase increases by the final amount paid; category is recalculated afterwards.
4. Credit purchases increase the outstanding amount; available credit = limit - outstanding.
