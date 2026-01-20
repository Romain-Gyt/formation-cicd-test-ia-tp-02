package cicd.order;

import com.devops.cicd.order.Order;
import com.devops.cicd.order.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private final OrderService service = new OrderService();

    @Test
    void computeTotal_should_validate_order_first() {
        Order invalid = new Order("   ", 1, 10.0, false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.computeTotal(invalid)
        );
        assertEquals("id must not be blank", ex.getMessage());
    }

    @Test
    void computeTotal_should_compute_subtotal_without_discount_or_priority() {
        // subtotal = 2 * 10 = 20 (pas de remise, pas de frais)
        Order o = new Order("A-1", 2, 10.0, false);

        double total = service.computeTotal(o);

        assertEquals(20.00, total, 0.0001);
    }

    @Test
    void computeTotal_should_apply_discount_when_subtotal_ge_100() {
        // subtotal = 10 * 10 = 100 => -5% => 95.00
        Order o = new Order("A-1", 10, 10.0, false);

        double total = service.computeTotal(o);

        assertEquals(95.00, total, 0.0001);
    }

    @Test
    void computeTotal_should_add_priority_fee_after_discount() {
        // subtotal = 100 => après remise = 95.00 => + 9.99 => 104.99
        Order o = new Order("A-1", 10, 10.0, true);

        double total = service.computeTotal(o);

        assertEquals(104.99, total, 0.0001);
    }

    @ParameterizedTest
    @CsvSource({
            // subtotal, priority, expected total
            // 99.99 < 100 => pas remise
            "3, 33.33, false, 99.99",
            // 100.00 => remise 5%
            "4, 25.00, false, 95.00",
            // 100.00 + priorité
            "4, 25.00, true, 104.99"
    })
    void computeTotal_should_handle_threshold_cases(int qty, double unitPrice, boolean priority, double expected) {
        Order o = new Order("A-1", qty, unitPrice, priority);
        double total = service.computeTotal(o);
        assertEquals(expected, total, 0.0001);
    }

    @Test
    void computeTotal_should_round_to_2_decimals_at_the_end() {
        // subtotal = 3 * 33.335 = 100.005 => remise 5% => 95.00475
        // arrondi final => 95.00 (arrondi à 2 décimales)
        Order o = new Order("A-1", 3, 33.335, false);

        double total = service.computeTotal(o);

        assertEquals(95.00, total, 0.0001);
    }
}
