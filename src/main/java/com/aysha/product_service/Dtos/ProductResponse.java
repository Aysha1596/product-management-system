package com.aysha.product_service.Dtos;

import lombok.*;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse implements Serializable {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer quantity;
    private String categoryName;
    private List<String> tags;

    private String manufacturer;
    private String warranty;
    private String color;
    private Double weight;
}