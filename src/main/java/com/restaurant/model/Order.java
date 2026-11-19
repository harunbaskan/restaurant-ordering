package com.restaurant.model;

import com.restaurant.exception.EmptyOrderException;
import com.restaurant.exception.InvalidQuantityException;
import com.restaurant.exception.ItemNotInOrderException;
import com.restaurant.exception.OrderNotModifiableException;
import com.restaurant.payment.Payment;
import com.restaurant.payment.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * An order of one customer. Only an OPEN order can be changed.
 * The order date is given from outside (no system clock), so tests are repeatable.
 */
public class Order {

    private final String id;
    private final Customer customer;
    private final LocalDate orderDate;
    private final Map<String, OrderLine> lines = new LinkedHashMap<>();
    private OrderStatus status = OrderStatus.OPEN;
    private Payment payment;

    public Order(String id, Customer customer, LocalDate orderDate) {
        this.id = id;
        this.customer = customer;
        this.orderDate = orderDate;
    }

    public void addItem(MenuItem item, int quantity) {
        ensureOpen();
        if (quantity <= 0) {
            throw new InvalidQuantityException("Quantity must be at least 1, but was " + quantity);
        }
        lines.merge(item.getId(), new OrderLine(item, quantity),
                (oldLine, newLine) -> oldLine.withExtraQuantity(quantity));
    }

    public void removeItem(String itemId) {
        ensureOpen();
        if (lines.remove(itemId) == null) {
            throw new ItemNotInOrderException("Order " + id + " does not contain item " + itemId);
        }
    }

    /** Functional style: map every line to its total, then add them up. */
    public BigDecimal getTotal() {
        return lines.values().stream()
                .map(OrderLine::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Pays the order with the given payment method (Strategy pattern).
     * Order does not know if it is cash or card: it depends on the PaymentMethod abstraction.
     * If the payment fails, the exception is thrown and the order stays OPEN.
     */
    public Payment pay(PaymentMethod method, LocalDate paymentDate) {
        ensureOpen();
        if (lines.isEmpty()) {
            throw new EmptyOrderException("Order " + id + " has no items and cannot be paid");
        }
        payment = method.pay(getTotal(), paymentDate);
        status = OrderStatus.PAID;
        return payment;
    }

    public Optional<Payment> getPayment() {
        return Optional.ofNullable(payment);
    }

    public void cancel() {
        ensureOpen();
        status = OrderStatus.CANCELLED;
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    private void ensureOpen() {
        if (status != OrderStatus.OPEN) {
            throw new OrderNotModifiableException("Order " + id + " is " + status + " and cannot be changed");
        }
    }

    public List<OrderLine> getLines() {
        return List.copyOf(lines.values());
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }
}
