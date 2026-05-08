package com.aysha.product_service.Entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String manufacturer;
    private String warranty;
    private String color;
    private Double weight;

    @OneToOne
    @JoinColumn(name = "product_id")
    private Product product;
}