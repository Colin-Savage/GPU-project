import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.stream.Collectors;

import com.neueda.leap.src.DTOs.OrderRequest;
import com.neueda.leap.src.Enums.OrderSideEnum;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

class OrderRequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void positiveOrderFieldsPassValidation() {
        OrderRequest request = new OrderRequest(1, 2, OrderSideEnum.BUY, 3, 10.00);

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void nonPositiveOrderFieldsAreRejected() {
        OrderRequest request = new OrderRequest(0, -1, OrderSideEnum.SELL, 0, -10.00);

        Set<String> invalidFields = validator.validate(request).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

        assertEquals(Set.of("userId", "instrumentId", "quantity", "price"), invalidFields);
    }
}