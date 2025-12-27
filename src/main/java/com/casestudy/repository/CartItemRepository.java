package com.casestudy.repository;

import com.casestudy.modals.Cart;
import com.casestudy.modals.CartItem;
import com.casestudy.modals.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    CartItem findByCartAndProductAndSize(Cart cart, Product product, String size);
}
