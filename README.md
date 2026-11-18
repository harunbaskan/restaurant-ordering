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
└── model       # MenuItem (Food, Drink, Dessert), Menu, Customer, Order
```

## Roadmap

- [x] Project setup (Maven + JUnit 5)
- [x] Exception hierarchy
- [x] Menu items (food, drinks, desserts) and menu
- [x] Customer and order (add / remove item, total, cancel)
- [ ] Payment methods with different rules (Strategy pattern)
- [ ] Order status notifications (Observer pattern)
- [ ] Restaurant service that connects menu, orders and payments
