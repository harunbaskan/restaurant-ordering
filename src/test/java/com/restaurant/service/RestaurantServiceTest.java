package com.restaurant.service;

import com.restaurant.exception.CardExpiredException;
import com.restaurant.exception.DuplicateOrderException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.exception.MenuItemNotFoundException;
import com.restaurant.exception.OrderNotFoundException;
import com.restaurant.exception.OrderNotModifiableException;
import com.restaurant.model.Customer;
import com.restaurant.model.Dessert;
import com.restaurant.model.Drink;
import com.restaurant.model.Food;
import com.restaurant.model.Menu;
import com.restaurant.model.OrderStatus;
import com.restaurant.observer.KitchenQueue;
import com.restaurant.payment.CashPayment;
import com.restaurant.payment.CreditCardPayment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestaurantServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 23);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    private RestaurantService service;
    private KitchenQueue kitchen;
    private Customer ali;
    private Customer ayse;

    @BeforeEach
    void setUp() {
        Menu menu = new Menu();
        menu.addItem(new Food("F1", "Burger", new BigDecimal("250.00")));
        menu.addItem(new Drink("D1", "Ayran", new BigDecimal("40.00")));
        menu.addItem(new Dessert("S1", "Baklava", new BigDecimal("120.00")));
        kitchen = new KitchenQueue();
        service = new RestaurantService(menu, List.of(kitchen));
        ali = new Customer("C1", "Ali");
        ayse = new Customer("C2", "Ayse");
    }

    @Test
    void getMenuReturnsAllItems() {
        assertEquals(3, service.getMenu().size());
    }

    @Test
    void createdOrderCanBeFoundById() {
        service.createOrder("O1", ali, TODAY);
        assertEquals("O1", service.findOrder("O1").getId());
    }

    @Test
    void creatingOrderWithUsedIdThrowsDuplicateOrderException() {
        service.createOrder("O1", ali, TODAY);
        assertThrows(DuplicateOrderException.class, () -> service.createOrder("O1", ayse, TODAY));
    }

    @Test
    void findingUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.findOrder("O9"));
    }

    @Test
    void addingMenuItemsUpdatesOrderTotal() {
        service.createOrder("O1", ali, TODAY);
        service.addItemToOrder("O1", "F1", 2);
        service.addItemToOrder("O1", "D1", 1);
        assertEquals(new BigDecimal("540.00"), service.getOrderTotal("O1"));
    }

    @Test
    void addingItemNotOnMenuThrowsMenuItemNotFoundException() {
        service.createOrder("O1", ali, TODAY);
        assertThrows(MenuItemNotFoundException.class, () -> service.addItemToOrder("O1", "X9", 1));
    }

    @Test
    void addingItemToUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.addItemToOrder("O9", "F1", 1));
    }

    @Test
    void removingItemUpdatesOrderTotal() {
        service.createOrder("O1", ali, TODAY);
        service.addItemToOrder("O1", "F1", 1);
        service.addItemToOrder("O1", "S1", 1);
        service.removeItemFromOrder("O1", "F1");
        assertEquals(new BigDecimal("120.00"), service.getOrderTotal("O1"));
    }

    @Test
    void payingOrderThroughServiceSendsItToKitchen() {
        service.createOrder("O1", ali, TODAY);
        service.addItemToOrder("O1", "F1", 1);
        service.payOrder("O1", new CashPayment(new BigDecimal("300.00")), TODAY);
        assertEquals(1, kitchen.getPendingOrders().size());
    }

    @Test
    void cancellingOrderThroughServiceChangesStatus() {
        service.createOrder("O1", ali, TODAY);
        service.cancelOrder("O1");
        assertEquals(OrderStatus.CANCELLED, service.findOrder("O1").getStatus());
    }

    @Test
    void getOrdersOfReturnsOnlyThatCustomersOrders() {
        service.createOrder("O1", ali, TODAY);
        service.createOrder("O2", ayse, TODAY);
        service.createOrder("O3", ali, TODAY);
        assertEquals(2, service.getOrdersOf("C1").size());
    }

    @Test
    void revenueCountsOnlyPaidOrdersOfThatDay() {
        service.createOrder("O1", ali, TODAY);
        service.addItemToOrder("O1", "F1", 1);
        service.payOrder("O1", new CashPayment(new BigDecimal("300.00")), TODAY);

        service.createOrder("O2", ayse, TODAY);
        service.addItemToOrder("O2", "D1", 1);
        service.payOrder("O2", new CreditCardPayment(LocalDate.of(2027, 1, 31), new BigDecimal("1000.00")), TODAY);

        service.createOrder("O3", ali, TODAY);
        service.addItemToOrder("O3", "S1", 1);
        service.cancelOrder("O3");

        service.createOrder("O4", ayse, TOMORROW);
        service.addItemToOrder("O4", "F1", 1);
        service.payOrder("O4", new CashPayment(new BigDecimal("250.00")), TOMORROW);

        assertEquals(new BigDecimal("290.00"), service.getRevenueOn(TODAY));
    }

    @Test
    void revenueOfDayWithoutPaymentsIsZero() {
        assertEquals(BigDecimal.ZERO, service.getRevenueOn(TODAY));
    }

    @Test
    void removingItemNotInOrderThroughServiceThrowsItemNotInOrderException() {
        service.createOrder("O1", ali, TODAY);
        assertThrows(ItemNotInOrderException.class, () -> service.removeItemFromOrder("O1", "F1"));
    }

    @Test
    void totalOfUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.getOrderTotal("O9"));
    }

    @Test
    void failedPaymentThroughServiceKeepsOrderOutOfKitchen() {
        service.createOrder("O1", ali, TODAY);
        service.addItemToOrder("O1", "F1", 1);
        CreditCardPayment expiredCard = new CreditCardPayment(TODAY.minusDays(1), new BigDecimal("1000.00"));
        assertThrows(CardExpiredException.class, () -> service.payOrder("O1", expiredCard, TODAY));
        assertTrue(kitchen.getPendingOrders().isEmpty());
    }

    @Test
    void payingUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class,
                () -> service.payOrder("O9", new CashPayment(new BigDecimal("100.00")), TODAY));
    }

    @Test
    void cancellingCancelledOrderThroughServiceThrowsOrderNotModifiableException() {
        service.createOrder("O1", ali, TODAY);
        service.cancelOrder("O1");
        assertThrows(OrderNotModifiableException.class, () -> service.cancelOrder("O1"));
    }

    @Test
    void cancellingUnknownOrderThrowsOrderNotFoundException() {
        assertThrows(OrderNotFoundException.class, () -> service.cancelOrder("O9"));
    }

    @Test
    void getOrdersOfCustomerWithoutOrdersReturnsEmptyList() {
        service.createOrder("O1", ali, TODAY);
        assertTrue(service.getOrdersOf("C2").isEmpty());
    }
}
