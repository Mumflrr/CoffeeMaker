package edu.ncsu.csc326.wolfcafe.service;

import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import java.util.List;

public interface OrderService {
    /**
     * Creates a new order for the specified customer with the given recipes.
     *
     * @param customerId the ID of the customer placing the order
     * @param recipeIds   the IDs of the recipes to be included in the order
     * @return the created order DTO
     */
    OrderDto createOrder(Long customerId, List<Long> recipeIds);

    /**
     * Marks the specified order as picked up by the customer.
     *
     * @param orderId the ID of the order to be picked up
     */
    void pickUpOrder(Long orderId);

    /**
     * Retrieves all orders.
     *
     * @return a list of all order DTOs
     */
    List<OrderDto> getAllOrders();

    /**
     * Retrieves the order with the specified ID.
     *
     * @param orderId the ID of the order to be retrieved
     * @return the order DTO
     */
    OrderDto getOrderById(Long orderId);

    /**
     * Updates the status of the specified order from PENDING to FULFILLED.
     *
     * @param orderId the ID of the order to be updated
     */
    void fulfillOrder(Long orderId);

    /**
     * Retrieves all orders placed by the customer with the specified ID.
     *
     * @param customerId the ID of the customer whose orders are to be retrieved
     * @return a list of order DTOs
     */
    List<OrderDto> getOrdersByCustomerId(Long customerId);

    /**
     * Retrieves all orders placed by the customer with the specified username.
     * 
     * @param username the username of the customer whose orders are to be retrieved
     * @return a list of order DTOs
     */
    List<OrderDto> getOrdersByUsername(String username);
}
