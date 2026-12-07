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
├── model       # MenuItem (Food, Drink, Dessert), Menu, Customer, Order, OrderLine
├── observer    # OrderListener (Observer): KitchenQueue, CustomerNotifier
├── payment     # PaymentMethod (Strategy): CashPayment, CreditCardPayment
└── service     # RestaurantService: get menu, create / pay / cancel orders, daily revenue
```

## Class diagram

```mermaid
classDiagram
    class MenuItem {
        <<abstract>>
        -String id
        -String name
        -BigDecimal price
        +getCategory() Category
    }
    MenuItem <|-- Food
    MenuItem <|-- Drink
    MenuItem <|-- Dessert

    class Menu {
        +addItem(MenuItem)
        +removeItem(String)
        +findById(String) MenuItem
        +getItemsByCategory(Category) List
        +getCheapestIn(Category) Optional
    }
    Menu o-- MenuItem

    class Order {
        -OrderStatus status
        +addItem(MenuItem, int)
        +removeItem(String)
        +getTotal() BigDecimal
        +pay(PaymentMethod, LocalDate) Payment
        +cancel()
        +addListener(OrderListener)
    }
    Order *-- OrderLine
    Order --> Customer
    OrderLine --> MenuItem

    class PaymentMethod {
        <<interface>>
        +pay(BigDecimal, LocalDate) Payment
    }
    PaymentMethod <|.. CashPayment
    PaymentMethod <|.. CreditCardPayment
    Order ..> PaymentMethod : uses
    Order --> Payment

    class OrderListener {
        <<interface>>
        +onStatusChanged(Order, OrderStatus, OrderStatus)
    }
    OrderListener <|.. KitchenQueue
    OrderListener <|.. CustomerNotifier
    Order o-- OrderListener : notifies

    class RestaurantService {
        +getMenu() List
        +createOrder(String, Customer, LocalDate) Order
        +addItemToOrder(String, String, int)
        +payOrder(String, PaymentMethod, LocalDate) Payment
        +cancelOrder(String)
        +getRevenueOn(LocalDate) BigDecimal
    }
    RestaurantService --> Menu
    RestaurantService o-- Order
```

## Payment rules

| Method | Rule |
|---|---|
| Cash | Cash given must be greater than zero and at least the total, change is returned |
| Credit card | Card must not be expired on the payment date, amount must fit the available limit, no change |

## Design patterns

- **Strategy** – `PaymentMethod` lets an order be paid with cash or credit card, each with its own rules.
  `Order` only knows the interface, so a new payment method can be added without changing `Order`.
- **Observer** – `OrderListener`s registered on an order are notified when it is paid or cancelled.
  `KitchenQueue` collects paid orders to prepare, `CustomerNotifier` keeps messages for the customer.

## Exception hierarchy

All exceptions are **unchecked** (they extend `RuntimeException`): they are caused by wrong use of
the API (unknown id, invalid quantity, paying twice...), so callers are not forced to catch them.

```
RuntimeException
└── RestaurantException
    ├── InvalidMenuItemException, DuplicateMenuItemException, MenuItemNotFoundException
    ├── InvalidCustomerException
    ├── InvalidOrderException, InvalidQuantityException, ItemNotInOrderException
    ├── OrderNotModifiableException, EmptyOrderException
    ├── OrderNotFoundException, DuplicateOrderException
    ├── OrderNotInKitchenException
    └── PaymentException
        ├── InvalidPaymentException
        ├── InsufficientCashException
        ├── CardExpiredException
        └── CardLimitExceededException
```

## Testing notes

- Every method that depends on a date takes the date as a parameter; the system clock is never read.
- No `System.out`: observers store their results so tests can check them.
- Every custom exception is thrown by at least one test.
