# PayNest Demo

## Overview

PayNest is a plain Java checkout demo. It creates an order, prompts the customer to select a payment rail, processes the order total through a shared `PaymentMethod` interface, and prints a receipt after successful payment.

Currency calculations use `BigDecimal` to avoid floating-point rounding errors. The order total is the sum of each item's price multiplied by its quantity.

## Prerequisites

- Java 21
- Maven Wrapper (`mvnw` and `mvnw.cmd` are included)
- No payment gateway SDKs or external services are used; payments are simulated.

## Run the application

### Windows (PowerShell)

```powershell
.\mvnw.cmd clean package
java -jar target/merchant-order-desk-and-catalogue-engine-1.0.0-SNAPSHOT.jar
```

### macOS / Linux

```bash
./mvnw clean package
java -jar target/merchant-order-desk-and-catalogue-engine-1.0.0-SNAPSHOT.jar
```

The application builds a demo order with a total of R17,300.00 and prompts for a payment method. Enter the number for Card, EFT, or Wallet, or enter `0` to cancel. Cash on Delivery is only offered when the order total is positive and no more than R1,000.00; it is therefore excluded from the default demo order. Invalid selections are rejected. If a payment is declined, checkout returns to the menu so another method can be selected or checkout can be cancelled.

The payment credentials and outcomes are sample data supplied by `PaymentMethodFactory`; this demo does not collect real card, bank, or wallet details.

## Example

For the default order, the menu and a successful EFT checkout look like this (the customer enters `2`):

```text
Choose a payment method:
1) CARD
2) EFT
3) WALLET
0) Cancel checkout
Selection: 2
Processing EFT payment of R17,300.00
Bank: CAPITEC
Account Holder: Lethabo
Account Number: **** 7890
Payment successful via EFT
Amount: R17,300.00

Checkout complete. Printing receipt...

=================================
 PAYNEST RECEIPT
=================================
Order ID: 101
Customer: Lethabo
---------------------------------
PS5 x1 R15,600.00
Controller x2 R1,700.00
---------------------------------
TOTAL: R17,300.00
=================================
```

## Design

`PaymentMethod` defines the common payment contract, including processing an amount, identifying the rail, and reporting whether it is available for that amount. `AbstractPaymentMethod` centralizes positive-amount validation. `CardPayment`, `EftPayment`, `WalletPayment`, and `CashOnDelivery` extend it with rail-specific behavior. The demo wallet starts with a configured balance of R20,000.00, declines payments above that balance, and deducts successful payments. Cash on Delivery retains its own order-total limit. `PaymentProcessor` checks availability and processes payments through the common contract, while `Order` remains responsible for calculating the order total.

This keeps rail-specific behavior out of order arithmetic. Adding a payment rail requires extending `AbstractPaymentMethod` with its rail-specific behavior and wiring it into the composition root (`PaymentMethodFactory`), rather than changing `Order`.

`RandFormatter` keeps Rand amounts consistent across the order, payment rails, processor, and receipt.

The payment relationships are:

```mermaid
classDiagram
    class PaymentMethod {
        <<interface>>
        +processPayment(amount) boolean
        +isAvailableFor(amount) boolean
        +getPaymentType() String
        +getSuccessMessage() String
    }
    class AbstractPaymentMethod
    class CardPayment
    class EftPayment
    class WalletPayment
    class CashOnDelivery
    class PaymentProcessor {
        +processPayment(method, amount) boolean
    }
    PaymentMethod <|.. AbstractPaymentMethod
    AbstractPaymentMethod <|-- CardPayment
    AbstractPaymentMethod <|-- EftPayment
    AbstractPaymentMethod <|-- WalletPayment
    AbstractPaymentMethod <|-- CashOnDelivery
    PaymentProcessor --> PaymentMethod : processes
```

Successful Card, EFT, and Wallet transactions report that payment was received. Cash on Delivery instead confirms that the order was placed and the amount will be collected on delivery.

## Processor routing and risk

The customer still chooses a payment method (Card, EFT, or Wallet); processor selection is automatic and independent. At checkout, the application creates a bank-scoped `Transaction` from the actual order total, demo bank (`CAPITEC`), and customer ID. The routed payment processor scores and routes that attempt before calling the selected provider and payment method. A HIGH risk label is recorded and displayed for downstream review; it does not itself decline the payment. Cash on Delivery is not bank-scoped and bypasses processor routing.

Routing proceeds in phases:

1. `BANK_SUPPORT` rejects unsupported banks immediately; fallback is never considered for them.
2. Matching provider-selection rules are considered by ascending priority. If priorities tie, rule IDs sort alphabetically. The first configured, bank-supporting, available provider wins.
3. If no primary provider qualifies, matching fallback rules are evaluated by priority. A fallback provider is chosen from `RoutingConfig.providerPriority`; `fallbackUsed` is true only when one is selected.

For example, an R800 FNB attempt selects Provider A via `AMOUNT_ROUTING` without fallback. An R2,500 CAPITEC attempt selects Provider B when available; if Provider B is unavailable, no provider can handle that bank under the default configuration, so the attempt is not processed. An R500 CAPITEC attempt uses Provider B as a fallback when it is available because the low-amount policy prefers Provider A, which does not support CAPITEC. The decision reason names that bank-support mismatch.

`RiskConfig` controls LOW/MEDIUM/HIGH amount limits and the transaction-frequency window and count. Frequency is evaluated per customer before the current attempt is added to history. The demo enables Provider B explicitly; provider availability can be toggled to exercise fallback and no-route outcomes. Production code should obtain the bank identifier and provider availability from its payment instruction and operations configuration rather than the demo values.

## Project structure

```text
unified-payment-system/
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── app/
│   │       │   └── PayNestApplication.java
│   │       ├── config/
│   │       │   ├── ApplicationConfig.java
│   │       │   ├── RiskConfig.java
│   │       │   └── RoutingConfig.java
│   │       ├── domain/
│   │       │   ├── Customer.java
│   │       │   ├── Order.java
│   │       │   ├── OrderItem.java
│   │       │   ├── Product.java
│   │       │   └── Transaction.java
│   │       ├── history/
│   │       │   ├── InMemoryTxnHistory.java
│   │       │   └── TransactionHistoryProvider.java
│   │       ├── money/
│   │       │   └── RandFormatter.java
│   │       ├── payment/
│   │       │   ├── AbstractPaymentMethod.java
│   │       │   ├── CardPayment.java
│   │       │   ├── CashOnDelivery.java
│   │       │   ├── EftPayment.java
│   │       │   ├── PaymentMethod.java
│   │       │   └── WalletPayment.java
│   │       ├── providers/
│   │       │   ├── PaymentProvider.java
│   │       │   ├── ProviderA.java
│   │       │   └── ProviderB.java
│   │       ├── risk/
│   │       │   ├── BasicRiskEvaluator.java
│   │       │   └── RiskLevel.java
│   │       ├── routing/
│   │       │   ├── DefaultRoutingEngine.java
│   │       │   ├── DecisionLogger.java
│   │       │   └── RouteDecision.java
│   │       ├── rules/
│   │       │   ├── AmountRoutingRule.java
│   │       │   ├── BankSupportRule.java
│   │       │   └── FallbackRule.java
│   │       ├── service/
│   │       │   ├── OrderService.java
│   │       │   ├── PaymentMethodFactory.java
│   │       │   ├── PaymentProcessor.java
│   │       │   ├── ProductCatalog.java
│   │       │   └── RoutedPaymentProcessor.java
│   │       └── summary/
│   │           └── ReceiptPrinter.java
│   └── test/
│       └── java/
│           ├── app/
│           │   └── PayNestApplicationTest.java
│           ├── domain/
│           │   ├── OrderTest.java
│           │   └── TransactionTest.java
│           ├── history/
│           │   └── InMemoryTxnHistoryTest.java
│           ├── payment/
│           │   └── WalletPaymentTest.java
│           ├── risk/
│           │   ├── BasicRiskEvaluatorTest.java
│           │   └── RiskConfigTest.java
│           ├── routing/
│           │   └── DefaultRoutingEngineTest.java
│           └── service/
│               └── RoutedPaymentProcessorTest.java
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Tests

The JUnit tests cover checkout and payment behavior, transaction validation, configurable risk tiers and velocity, routing priority and fallback cases, and that checkout processing stops when no provider is eligible.

### Windows

```powershell
.\mvnw.cmd test
```

### macOS / Linux

```bash
./mvnw test
```
