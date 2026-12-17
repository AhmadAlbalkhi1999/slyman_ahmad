package com.example.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PaymentGateway paymentGateway;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(paymentGateway);
    }

    @Test
    void successfulCheckoutReturnsPaidAndCorrectTotal() {
        when(paymentGateway.charge("C-10", 60.0)).thenReturn(true);

        Order order = orderService.checkout("C-10", 2, 30.0);

        assertNotNull(order.getId());
        assertEquals("PAID", order.getStatus());
        assertEquals(60.0, order.getTotal(), 0.001);
        verify(paymentGateway).charge("C-10", 60.0);
       
    }

    @Test
    void declinedPaymentReturnsFailedStatus() {
        when(paymentGateway.charge("C-20", 40.0)).thenReturn(false);

        Order order = orderService.checkout("C-20", 2, 20.0);

        assertEquals("FAILED", order.getStatus());
        assertEquals(40.0, order.getTotal(), 0.001);
        verify(paymentGateway).charge("C-20", 40.0);
    }

    @Test
    void missingCustomerIdIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout(null, 2, 10.0));
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("   ", 2, 10.0));

        verifyNoInteractions(paymentGateway);
    }

    @Test
    void zeroQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-10", 0, 15.0));

        verifyNoInteractions(paymentGateway);
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-10", -3, 15.0));

        verifyNoInteractions(paymentGateway);
    }

    @Test
    void zeroOrNegativeUnitPriceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-10", 2, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("C-10", 2, -5.0));

        verifyNoInteractions(paymentGateway);
    }

    @Test
    void subtotalExactly100DoesNotReceiveDiscount() {
        when(paymentGateway.charge("C-30", 100.0)).thenReturn(true);

        Order order = orderService.checkout("C-30", 2, 50.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(100.0, order.getTotal(), 0.001);
        verify(paymentGateway).charge("C-30", 100.0);
    }

    @Test
    void subtotalJustAbove100ReceivesTenPercentDiscount() {
        when(paymentGateway.charge("C-31", 90.9)).thenReturn(true);

        Order order = orderService.checkout("C-31", 1, 101.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(90.9, order.getTotal(), 0.001);
        verify(paymentGateway).charge("C-31", 90.9);
    }
}