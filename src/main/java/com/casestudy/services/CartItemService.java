package com.casestudy.services;

import com.casestudy.modals.Cart;
import com.casestudy.modals.CartItem;

public interface CartItemService {

    CartItem updateCartItem(Long userId, Long cartItemId, CartItem cartItem) throws Exception;
    void removeCartItem(Long userId, Long cartItemId) throws Exception;
    CartItem findCartItemById(Long cartItemId) throws Exception;
}
