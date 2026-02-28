package com.example.ddd;

import com.example.ddd.entity.*;
import com.example.ddd.vo.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class DomainTest {

    // ──────────────────────────── Money ────────────────────────────

    @Test
    void testMoneyAdd() {
        Money m1 = new Money(new BigDecimal("10.00"), "USD");
        Money m2 = new Money(new BigDecimal("20.00"), "USD");

        assertEquals(new Money(new BigDecimal("30.00"), "USD"), m1.add(m2));
        assertEquals("$30.00", m1.add(m2).toDisplayString());
    }

    @Test
    void testMoneySubtract() {
        Money m1 = new Money(new BigDecimal("50.00"), "USD");
        Money m2 = new Money(new BigDecimal("15.00"), "USD");

        assertEquals(new Money(new BigDecimal("35.00"), "USD"), m1.subtract(m2));
    }

    @Test
    void testMoneyCurrencyMismatch() {
        Money m1 = new Money(new BigDecimal("10.00"), "USD");
        assertThrows(IllegalArgumentException.class,
                () -> m1.add(new Money(BigDecimal.TEN, "EUR")));
    }

    // ──────────────────────────── Dimensions ────────────────────────────

    @Test
    void testDimensionsAndVolume() {
        Dimensions d = new Dimensions(10, 5, 2);
        assertEquals(100.0, d.calculateVolume());
        assertTrue(d.fitsIn(11, 6, 3));
        assertFalse(d.fitsIn(9, 6, 3));
    }

    // ──────────────────────────── ProductDetails ────────────────────────────

    @Test
    void testProductDetailsShortDescription() {
        Dimensions dims = new Dimensions(1, 1, 1);
        ProductDetails short_ = new ProductDetails("Widget", "Short desc", dims);
        assertEquals("Short desc", short_.getShortDescription());

        String longDesc = "This is a very long description that exceeds fifty characters easily";
        ProductDetails long_ = new ProductDetails("Widget", longDesc, dims);
        assertTrue(long_.getShortDescription().endsWith("..."));
        assertEquals(50, long_.getShortDescription().length());
    }

    @Test
    void testProductDetailsBlankNameThrows() {
        Dimensions dims = new Dimensions(1, 1, 1);
        assertThrows(IllegalArgumentException.class,
                () -> new ProductDetails("", "desc", dims));
    }

    // ──────────────────────────── Address ────────────────────────────

    @Test
    void testAddressValidation() {
        // Неправильний поштовий код для UA
        assertThrows(IllegalArgumentException.class,
                () -> new Address("UA", "Kyiv", "Street", "123"));
        // Правильний поштовий код для UA
        assertDoesNotThrow(() -> new Address("UA", "Kyiv", "Street", "01234"));
    }

    @Test
    void testAddressToString() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        assertEquals("Broadway, NY, USA 10001", addr.toString());
    }

    // ──────────────────────────── OrderStatus ────────────────────────────

    @Test
    void testOrderStatusTransitions() {
        assertTrue(OrderStatus.NEW.canTransitionTo(OrderStatus.CONFIRMED));
        assertFalse(OrderStatus.NEW.canTransitionTo(OrderStatus.SHIPPED));
        assertFalse(OrderStatus.DELIVERED.canTransitionTo(OrderStatus.NEW));
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.SHIPPED));
        assertTrue(OrderStatus.SHIPPED.canTransitionTo(OrderStatus.DELIVERED));
    }

    // ──────────────────────────── Order aggregate ────────────────────────────

    @Test
    void testOrderAddItemAndTotal() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("John", "Doe"), new Email("john@example.com"), addr);
        Order order = new Order(UUID.randomUUID(), customer, addr);

        OrderItemDetails item = new OrderItemDetails(UUID.randomUUID(), 2,
                new Money(new BigDecimal("50.00"), "USD"));
        order.addItem(item);

        assertEquals(new Money(new BigDecimal("100.00"), "USD"), order.getTotalPrice());
        assertEquals(OrderStatus.NEW, order.getStatus());
    }

    @Test
    void testOrderStatusChange() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("John", "Doe"), new Email("john@example.com"), addr);
        Order order = new Order(UUID.randomUUID(), customer, addr);

        order.changeStatus(OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());

        // Неможливо додати товар до підтвердженого замовлення
        assertThrows(IllegalStateException.class,
                () -> order.addItem(new OrderItemDetails(UUID.randomUUID(), 1,
                        new Money(new BigDecimal("10.00"), "USD"))));
    }

    @Test
    void testOrderRemoveItem() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("John", "Doe"), new Email("john@example.com"), addr);
        Order order = new Order(UUID.randomUUID(), customer, addr);

        OrderItemDetails item = new OrderItemDetails(UUID.randomUUID(), 2,
                new Money(new BigDecimal("50.00"), "USD"));
        order.addItem(item);
        assertEquals(new Money(new BigDecimal("100.00"), "USD"), order.getTotalPrice());

        order.removeItem(item);
        assertEquals(0, order.getItems().size());
        assertEquals(new Money(BigDecimal.ZERO.setScale(2), "USD"), order.getTotalPrice());
    }

    @Test
    void testOrderRemoveItemAfterShippedThrows() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("John", "Doe"), new Email("john@example.com"), addr);
        Order order = new Order(UUID.randomUUID(), customer, addr);
        OrderItemDetails item = new OrderItemDetails(UUID.randomUUID(), 1,
                new Money(new BigDecimal("10.00"), "USD"));
        order.addItem(item);
        order.changeStatus(OrderStatus.CONFIRMED);

        assertThrows(IllegalStateException.class, () -> order.removeItem(item));
    }

    @Test
    void testOrderChangeShippingAddress() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("John", "Doe"), new Email("john@example.com"), addr);
        Order order = new Order(UUID.randomUUID(), customer, addr);

        Address newAddr = new Address("USA", "LA", "Sunset", "90001");
        order.changeShippingAddress(newAddr);
        assertEquals(newAddr, order.getShippingAddress());

        // Після SHIPPED змінити не можна
        order.changeStatus(OrderStatus.CONFIRMED);
        order.changeStatus(OrderStatus.SHIPPED);
        assertThrows(IllegalStateException.class, () -> order.changeShippingAddress(addr));
    }

    // ──────────────────────────── Customer aggregate ────────────────────────────

    @Test
    void testCustomerHasActiveOrders() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("Jane", "Doe"), new Email("jane@example.com"), addr);

        assertFalse(customer.hasActiveOrders());

        Order order = new Order(UUID.randomUUID(), customer, addr);
        customer.addOrder(order);
        assertTrue(customer.hasActiveOrders());

        // Довести до DELIVERED — більше не активне
        order.changeStatus(OrderStatus.CONFIRMED);
        order.changeStatus(OrderStatus.SHIPPED);
        order.changeStatus(OrderStatus.DELIVERED);
        assertFalse(customer.hasActiveOrders());
    }

    @Test
    void testCustomerChangeAddressBlockedByActiveOrders() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("Jane", "Doe"), new Email("jane@example.com"), addr);
        Order order = new Order(UUID.randomUUID(), customer, addr);
        customer.addOrder(order); // order is NEW → active

        Address newAddr = new Address("USA", "LA", "Sunset", "90001");
        assertThrows(IllegalStateException.class, () -> customer.changeAddress(newAddr));
    }

    @Test
    void testCustomerChangeAddressAllowedWhenNoActiveOrders() {
        Address addr = new Address("USA", "NY", "Broadway", "10001");
        Customer customer = new Customer(UUID.randomUUID(),
                new Name("Jane", "Doe"), new Email("jane@example.com"), addr);

        Address newAddr = new Address("USA", "LA", "Sunset", "90001");
        assertDoesNotThrow(() -> customer.changeAddress(newAddr));
        assertEquals(newAddr, customer.getAddress());
    }

    // ──────────────────────────── Product aggregate ────────────────────────────

    @Test
    void testProductStock() {
        Dimensions dims = new Dimensions(1, 1, 1);
        ProductDetails details = new ProductDetails("Laptop", "Cool laptop", dims);
        Money cost = new Money(new BigDecimal("800.00"), "USD");
        Product product = new Product(UUID.randomUUID(), details,
                new Money(new BigDecimal("1000.00"), "USD"), cost, new Stock(10));

        assertTrue(product.isAvailable(5));
        product.decreaseStock(3);
        assertEquals(7, product.getStock().getQuantity());

        assertThrows(IllegalStateException.class, () -> product.decreaseStock(10));
    }

    @Test
    void testProductUpdatePriceBelowCostThrows() {
        Dimensions dims = new Dimensions(1, 1, 1);
        ProductDetails details = new ProductDetails("Laptop", "Cool laptop", dims);
        Money cost = new Money(new BigDecimal("800.00"), "USD");
        Product product = new Product(UUID.randomUUID(), details,
                new Money(new BigDecimal("1000.00"), "USD"), cost, new Stock(5));

        // Ціна нижче собівартості — заборонено
        assertThrows(IllegalArgumentException.class,
                () -> product.updatePrice(new Money(new BigDecimal("799.00"), "USD")));

        // Ціна рівна собівартості — дозволено
        assertDoesNotThrow(() -> product.updatePrice(new Money(new BigDecimal("800.00"), "USD")));
    }

    @Test
    void testProductConstructorPriceBelowCostThrows() {
        Dimensions dims = new Dimensions(1, 1, 1);
        ProductDetails details = new ProductDetails("Laptop", "Cool laptop", dims);
        Money cost = new Money(new BigDecimal("800.00"), "USD");

        assertThrows(IllegalArgumentException.class,
                () -> new Product(UUID.randomUUID(), details,
                        new Money(new BigDecimal("500.00"), "USD"), cost, new Stock(5)));
    }
}
