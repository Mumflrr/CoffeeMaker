package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.dto.UserDto;
import edu.ncsu.csc326.wolfcafe.entity.Order;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.entity.User;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Converts between Order and OrderDto entity
 */
public class OrderMapper {

    /**
     * Converts an Order entity to an OrderDto
     * @param order Order to convert
     * @return OrderDto
     */
    public static OrderDto mapToOrderDto(Order order) {
        UserDto customerDto = UserMapper.mapToUserDto(order.getCustomer());
        List<RecipeDto> recipesDtos = order.getRecipes().stream()
                .map(RecipeMapper::mapToRecipeDto)
                .collect(Collectors.toList());

        return new OrderDto(
                order.getId(),
                customerDto,
                recipesDtos,
                order.getSubtotal(),
                order.getTaxAmount(),
                order.getTipAmount(),
                order.getTotal(),
                order.getStatus(),
                order.getCreatedDateTime(),
                order.getFulfillmentTime()
        );
    }

    /**
     * Converts an OrderDto to an Order entity
     * @param orderDto OrderDto to convert
     * @return Order
     */
    public static Order mapToOrder(OrderDto orderDto) {
        User customer = UserMapper.mapToUser(orderDto.getCustomer());
        List<Recipe> recipes = orderDto.getItems().stream()
                .map(RecipeMapper::mapToRecipe)
                .collect(Collectors.toList());

        return new Order(
                orderDto.getId(),
                customer,
                recipes,
                orderDto.getSubtotal(),
                orderDto.getTaxAmount(),
                orderDto.getTipAmount(),
                orderDto.getTotal(),
                orderDto.getStatus(),
                orderDto.getCreatedDateTime(),
                orderDto.getFulfillmentTime()
        );
    }
}