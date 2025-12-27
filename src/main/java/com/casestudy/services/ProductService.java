package com.casestudy.services;

import com.casestudy.exceptions.ProductException;
import com.casestudy.modals.Product;
import com.casestudy.modals.Seller;
import com.casestudy.request.CreateProductRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {
    Product createProduct(CreateProductRequest request, Seller seller);
    void deleteProduct(Long id) throws ProductException;
    Product updateProduct(Long id, Product product) throws ProductException;
    Product findProductById(Long id) throws ProductException;
    List<Product> searchProduct(String query);
    Page<Product> getAllProducts(
            String category,
            String brand,
            String colors,
            String sizes,
            Integer minPrice,
            Integer maxPrice,
            Integer minDiscount,
            String sort,
            String stock,
            Integer pageNumber
    );

    List<Product> getProductsBySellerId(Long sellerId);
}
