package com.casestudy.request;

import lombok.Data;

import java.util.List;

@Data
public class CreateProductRequest {
    private String title;
    private String description;
    private Long mrpPrice;
    private Long sellingPrice;
    private String color;
    private List<String> images;
    private String category;
    private String category2;
    private String category3;

    private String sizes;
}
