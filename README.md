# Restaurant Ordering – Advanced OOP Final Project

A small restaurant ordering domain written in **Java 17** and tested with **JUnit 5**.
There is no `main` method or user interface: the code is executed only through the unit tests.

## Run the tests

```bash
mvn test
```

## Package structure

```
com.restaurant
├── exception   # RestaurantException (base) and specific exceptions
├── model       # MenuItem (Food, Drink, Dessert), Menu, Customer, Order
├── observer    # OrderListener (Observer): KitchenQueue, CustomerNotifier
├── payment     # PaymentMethod (Strategy): CashPayment, CreditCardPayment
└── service     # RestaurantService: get menu, create / pay / cancel orders, daily revenue
```

## Payment rules

| Method | Rule |
|---|---|
| Cash | Cash given must be at least the total, change is returned |
| Credit card | Card must not be expired on the payment date, amount must fit the available limit, no change |

## Design patterns

- **Strategy** – `PaymentMethod` lets an order be paid with cash or credit card, each with its own rules.
- **Observer** – `OrderListener`s registered on an order are notified when it is paid or cancelled.
  `KitchenQueue` collects paid orders to prepare, `CustomerNotifier` keeps messages for the customer.

## Roadmap

- [x] Project setup (Maven + JUnit 5)
- [x] Exception hierarchy
- [x] Menu items (food, drinks, desserts) and menu
- [x] Customer and order (add / remove item, total, cancel)
- [x] Payment methods with different rules (Strategy pattern)
- [x] Order status notifications (Observer pattern)
- [x] Restaurant service that connects menu, orders and payments
