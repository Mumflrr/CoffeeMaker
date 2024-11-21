package edu.ncsu.csc326.wolfcafe.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;

import java.time.*;
/**
 * .The taxrate
 */
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne // Changed from @ManyToMany
    @JoinColumn(name = "customer_id") // Add join column
    @JsonBackReference(value = "user-order")
    private User customer;
    
    @ManyToMany
    @JoinTable(
        name = "order_recipes",
        joinColumns = @JoinColumn(name = "order_id"),
        inverseJoinColumns = @JoinColumn(name = "recipe_id")
    )
    private List<Recipe> recipes;
    
    @Column(name = "subtotal")
    private double subtotal;
    
    @Column(name = "tax_amount")
    private double taxAmount;
    
    @Column(name = "tip_amount")
    private double tipAmount;
    
    @Column(name = "total")
    private double total;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OrderStatus status;
    
    @Column(name = "created_date_time")
    private LocalDateTime createdDateTime;
    
    @Column(name = "fulfillment_time")
    private LocalDateTime fulfillmentTime;
}
