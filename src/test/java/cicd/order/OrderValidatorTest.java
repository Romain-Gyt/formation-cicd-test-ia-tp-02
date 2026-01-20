package cicd.order;

import com.devops.cicd.order.Order;
import com.devops.cicd.order.OrderValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderValidatorTest {

    @Test
    void validate_should_reject_null_order() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> OrderValidator.validate(null)
        );
        assertEquals("order must not be null", ex.getMessage());
    }

    @Test
    void validate_should_reject_blank_id() {
        Order o = new Order("   ", 1, 10.0, false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> OrderValidator.validate(o)
        );
        assertEquals("id must not be blank", ex.getMessage());
    }

    @Test
    void validate_should_reject_quantity_le_0() {
        Order o = new Order("A-1", 0, 10.0, false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> OrderValidator.validate(o)
        );
        assertEquals("quantity must be > 0", ex.getMessage());
    }

    @Test
    void validate_should_reject_unit_price_le_0() {
        Order o = new Order("A-1", 1, 0.0, false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> OrderValidator.validate(o)
        );
        assertEquals("unitPrice must be > 0", ex.getMessage());
    }

    @Test
    void validate_should_accept_valid_order() {
        Order o = new Order("A-1", 2, 10.0, true);
        assertDoesNotThrow(() -> OrderValidator.validate(o));
    }
}
