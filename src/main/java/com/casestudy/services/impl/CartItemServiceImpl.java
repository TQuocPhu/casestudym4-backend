package com.casestudy.services.impl;

import com.casestudy.modals.CartItem;
import com.casestudy.modals.User;
import com.casestudy.repository.CartItemRepository;
import com.casestudy.repository.CartRepository;
import com.casestudy.services.CartItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartItemServiceImpl implements CartItemService {

    private final CartItemRepository cartItemRepository;

    @Override
    public CartItem updateCartItem(Long userId, Long cartItemId, CartItem cartItem) throws Exception {

        CartItem item = findCartItemById(cartItemId);

        User cartItemUser = item.getCart().getUser();

        if(cartItemUser.getId().equals(userId)) {
            item.setQuantity(cartItem.getQuantity());
            item.setMrpPrice((int) (item.getQuantity() * item.getProduct().getMrpPrice()));
            item.setSellingPrice((int) (item.getQuantity() * item.getProduct().getSellingPrice()));
            return cartItemRepository.save(item);
        } else {
            throw new Exception("you can't update this cartItem");
        }
    }

    @Override
    public void removeCartItem(Long userId, Long cartItemId) throws Exception {

        CartItem item = findCartItemById(cartItemId);

        User cartItemUser = item.getCart().getUser();

        if(cartItemUser.getId().equals(userId)) {
            cartItemRepository.delete(item);
        } else {
            throw new Exception("you can't delete cart item");
        }
    }

    @Override
    public CartItem findCartItemById(Long cartItemId) throws Exception {
        return cartItemRepository.findById(cartItemId).orElseThrow(()->
            new Exception("cart item not found"));
    }
}
