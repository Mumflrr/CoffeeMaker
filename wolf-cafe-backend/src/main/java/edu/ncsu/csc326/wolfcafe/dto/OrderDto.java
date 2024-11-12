package edu.ncsu.csc326.wolfcafe.dto;
import edu.ncsu.csc326.wolfcafe.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;
import java.time.*;

/**
 * The DTO class for our Order Entity
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderDto {
    private Long id;
    private UserDto customer;
    private List<RecipeDto> items;
    private double subtotal;
    private double taxAmount;
    private double tipAmount;
    private double total;
    private OrderStatus status;
    private LocalDateTime createdDateTime;
    private LocalDateTime fulfillmentTime;
}
