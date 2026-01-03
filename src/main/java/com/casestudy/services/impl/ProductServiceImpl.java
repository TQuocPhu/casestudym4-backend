package com.casestudy.services.impl;

import com.casestudy.exceptions.ProductException;
import com.casestudy.modals.Category;
import com.casestudy.modals.Product;
import com.casestudy.modals.Seller;
import com.casestudy.repository.CategoryRepository;
import com.casestudy.repository.ProductRepository;
import com.casestudy.request.CreateProductRequest;
import com.casestudy.services.ProductService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public Product createProduct(
            CreateProductRequest request, Seller seller)
    {
        Category category1 = categoryRepository.findByCategoryId(request.getCategory());
        if(category1 == null){
            Category category = new Category();
            category.setCategoryId(request.getCategory());
            category.setLevel(1);
            category1 = categoryRepository.save(category);
        }

        Category category2 = categoryRepository.findByCategoryId(request.getCategory2());
        if(category2 == null){
            Category category = new Category();
            category.setCategoryId(request.getCategory2());
            category.setLevel(2);
            category.setParentCategory(category1);
            category2 = categoryRepository.save(category);
        }

        Category category3 = categoryRepository.findByCategoryId(request.getCategory3());
        if(category3 == null){
            Category category = new Category();
            category.setCategoryId(request.getCategory3());
            category.setLevel(3);
            category.setParentCategory(category2);
            category3 = categoryRepository.save(category);
        }

        int discountPercentage = calculateDiscountPercentage(request.getMrpPrice(), request.getSellingPrice());

        Product product = new Product();
        product.setSeller(seller);
        product.setCategory(category3);
        product.setDescription(request.getDescription());
        product.setCreatedAt(LocalDateTime.now());
        product.setTitle(request.getTitle());
        product.setColor(request.getColor());
        product.setSellingPrice(request.getSellingPrice());
        product.setImages(request.getImages());
        product.setMrpPrice(request.getMrpPrice());
        product.setSizes(request.getSizes());
        product.setDiscountPercent(discountPercentage);

        return productRepository.save(product);
    }

    private int calculateDiscountPercentage(Long mrpPrice, Long sellingPrice) {
        if(mrpPrice <= 0) {
            throw new IllegalArgumentException("MrpPrice must be greater than 0");
        }
//        double discount = mrpPrice - sellingPrice;
//        double discountPercentage = Math.round(discount * 100.0) / 100.0;
//
//        return (int) discountPercentage;
        double discount = ((double)(mrpPrice - sellingPrice) / mrpPrice) * 100;
        return (int) Math.round(discount);
    }

    @Override
    public void deleteProduct(Long id) throws ProductException {
        Product product = findProductById(id);
        if(product != null){
            productRepository.delete(product);
        }
    }

    @Override
    public Product updateProduct(Long id, Product product) throws ProductException {
        findProductById(id);
        product.setId(id);

        return productRepository.save(product);
    }

    @Override
    public Product findProductById(Long id) throws ProductException {
        return productRepository.findById(id).orElseThrow(() ->
                new ProductException("Product not found with id " + id));
    }

    @Override
    public List<Product> searchProduct(@Param("query") String query) {
        return productRepository.searchProduct(query);
    }

    @Override
    public Page<Product> getAllProducts(
            String category,
            String brand,
            String colors,
            String sizes,
            Integer minPrice, Integer maxPrice,
            Integer minDiscount,
            String sort,
            String stock,
            Integer pageNumber)
    {
        Specification<Product> specification = (root, query, criteriaBuilder)->{
            List<Predicate> predicates = new ArrayList<>();

//            if(category != null){
//                Join<Product, Category> categoryJoin = root.join("category", JoinType.INNER);
//                predicates.add(criteriaBuilder.equal(categoryJoin.get("categoryId"),  category));
//            }
            if (category != null && !category.isBlank()) {
                Join<Product, Category> categoryJoin = root.join("category");
                predicates.add(
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(categoryJoin.get("categoryId")),
                                category.trim().toLowerCase()
                        )
                );
            }

            if(colors != null && !colors.isEmpty()){
//                System.out.println("colors: " + colors);
//                predicates.add(criteriaBuilder.like(root.get("color"), "%" + colors + "%"));
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("color")),
                                "%" + colors.toLowerCase() + "%"
                        )
                );

            }

            if(sizes != null && !sizes.isEmpty()){
                predicates.add(criteriaBuilder.like(root.get("sizes"), "%" + sizes + "%"));
            }

            if(minPrice != null){
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("sellingPrice"), minPrice));
            }

            if(maxPrice != null){
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("sellingPrice"), maxPrice));
            }

            if(minDiscount != null){
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("discountPercent"), minDiscount));
            }

            if(stock != null){
                predicates.add(criteriaBuilder.equal(root.get("stock"), stock));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        Pageable pageable;
        if(sort != null && !sort.isEmpty()){
            pageable = switch (sort) {
                case "price_low" -> PageRequest.of(pageNumber != null ? pageNumber : 0, 10,
                        Sort.by("sellingPrice").ascending());
                case "price_high" -> PageRequest.of(pageNumber != null ? pageNumber : 0, 10,
                        Sort.by("sellingPrice").descending());
                default -> PageRequest.of(pageNumber != null ? pageNumber : 0, 10,
                        Sort.unsorted());
            };
        } else {
            pageable = PageRequest.of(pageNumber != null ? pageNumber : 0, 10, Sort.unsorted());
        }

        return productRepository.findAll(specification, pageable);
    }

    @Override
    public List<Product> getProductsBySellerId(Long sellerId) {

        return productRepository.findBySellerId(sellerId);
    }
}
