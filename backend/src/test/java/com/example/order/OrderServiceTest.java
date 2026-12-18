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
    private PaymentGateway gatewayMock;

    private OrderService service;

    @BeforeEach
    void initOrderService() {
        service = new OrderService(gatewayMock);
    }

    @Test
    void shouldCompleteOrderAsPaidWithCorrectTotal() {
        when(gatewayMock.charge("Ahmad1", 75.0)).thenReturn(true);

        Order result = service.checkout("Ahmad1", 3, 25.0);

        assertNotNull(result.getId());
        assertEquals("PAID", result.getStatus());
        assertEquals(75.0, result.getTotal(), 0.001);
        verify(gatewayMock).charge("Ahmad1", 75.0);
    }

    @Test
    void shouldMarkOrderAsFailedWhenPaymentDeclined() {
        when(gatewayMock.charge("Ahmad2", 60.0)).thenReturn(false);

        Order result = service.checkout("Ahmad2", 4, 15.0);

        assertEquals("FAILED", result.getStatus());
        assertEquals(60.0, result.getTotal(), 0.001);
        verify(gatewayMock).charge("Ahmad2", 60.0);
    }

    @Test
    void shouldRejectOrderWhenCustomerIdIsMissing() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(null, 1, 20.0));
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("   ", 1, 20.0));

        verifyNoInteractions(gatewayMock);
    }

    @Test
    void shouldRejectOrderWhenQuantityIsZero() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("Ahmad3", 0, 12.5));

        verifyNoInteractions(gatewayMock);
    }

    @Test
    void shouldRejectOrderWhenQuantityIsNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("slyman2", -5, 18.0));

        verifyNoInteractions(gatewayMock);
    }

    @Test
    void shouldRejectOrderWhenUnitPriceIsZeroOrNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("slyman3", 3, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("slyman3", 3, -10.0));

        verifyNoInteractions(gatewayMock);
    }

    @Test
    void shouldNotApplyDiscountWhenSubtotalIsExactly100() {
        when(gatewayMock.charge("slyman4", 100.0)).thenReturn(true);

        Order result = service.checkout("slyman4", 4, 25.0);

        assertEquals("PAID", result.getStatus());
        assertEquals(100.0, result.getTotal(), 0.001);
        verify(gatewayMock).charge("slyman4", 100.0);
    }

    @Test
    void shouldApplyTenPercentDiscountWhenSubtotalExceeds100() {
        when(gatewayMock.charge("Ahmad4", 90.9)).thenReturn(true);

        Order result = service.checkout("Ahmad4", 2, 50.5);

        assertEquals("PAID", result.getStatus());
        assertEquals(90.9, result.getTotal(), 0.001);
        verify(gatewayMock).charge("Ahmad4", 90.9);
    }
}