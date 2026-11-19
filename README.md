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
└── payment     # PaymentMethod (Strategy): CashPayment, CreditCardPayment
```

## Payment rules

| Method | Rule |
|---|---|
| Cash | Cash given must be at least the total, change is returned |
| Credit card | Card must not be expired on the payment date, amount must fit the available limit, no change |

## Roadmap

- [x] Project setup (Maven + JUnit 5)
- [x] Exception hierarchy
- [x] Menu items (food, drinks, desserts) and menu
- [x] Customer and order (add / remove item, total, cancel)
- [x] Payment methods with different rules (Strategy pattern)
- [ ] Order status notifications (Observer pattern)
- [ ] Restaurant service that connects menu, orders and payments
