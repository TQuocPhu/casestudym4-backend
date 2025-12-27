package com.casestudy.services;

import com.casestudy.modals.Cart;
import com.casestudy.modals.CartItem;
import com.casestudy.modals.Product;
import com.casestudy.modals.User;

public interface CartService {
    CartItem addCartItem(
            User user,
            Product product,
            String size,
            int quantity
    );

    Cart findUserCart(User user);
}
