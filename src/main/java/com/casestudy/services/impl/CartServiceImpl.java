package com.casestudy.services.impl;

import com.casestudy.modals.Cart;
import com.casestudy.modals.CartItem;
import com.casestudy.modals.Product;
import com.casestudy.modals.User;
import com.casestudy.repository.CartItemRepository;
import com.casestudy.repository.CartRepository;
import com.casestudy.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;

    @Override
    public CartItem addCartItem(
            User user, Product product, String size, int quantity) {

        Cart cart = findUserCart(user);

        CartItem isPresent = cartItemRepository.findByCartAndProductAndSize(cart, product, size);

//        if(isPresent == null) {
//            CartItem cartItem = new CartItem();
//
//            cartItem.setProduct(product);
//            cartItem.setSize(size);
//            cartItem.setQuantity(quantity);
//            cartItem.setUserId(user.getId());
//
//            int totalPrice = Math.toIntExact(quantity * product.getSellingPrice());
//            cartItem.setSellingPrice(totalPrice);
//            cartItem.setMrpPrice((int) (quantity * product.getMrpPrice()));
//
//            cart.getCartItems().add(cartItem);
//            cartItem.setCart(cart);
//
//            return cartItemRepository.save(cartItem);
//        }

        if (isPresent == null) {
            CartItem cartItem = new CartItem();

            cartItem.setProduct(product);
            cartItem.setSize(size);
            cartItem.setQuantity(quantity);
            cartItem.setUserId(user.getId());
            cartItem.setCart(cart);

            cartItem.setSellingPrice((int) (quantity * product.getSellingPrice()));
            cartItem.setMrpPrice((int) (quantity * product.getMrpPrice()));

            cart.getCartItems().add(cartItem);

            cartItemRepository.save(cartItem);
        } else {
            isPresent.setQuantity(isPresent.getQuantity() + quantity);
            isPresent.setSellingPrice((int) (isPresent.getQuantity() * product.getSellingPrice()));
            isPresent.setMrpPrice((int) (isPresent.getQuantity() * product.getMrpPrice()));
            cartItemRepository.save(isPresent);
        }
//        return isPresent;
        findUserCart(user);

        return isPresent == null
                ? cartItemRepository.findByCartAndProductAndSize(cart, product, size)
                : isPresent;
    }

    @Override
    public Cart findUserCart(User user) {

        Cart cart = cartRepository.findByUserId(user.getId());

        if (cart == null) {
            cart = new Cart();
            cart.setUser(user);
            cart = cartRepository.save(cart);
        }

        int totalPrice = 0;
        int totalDiscountedPrice = 0;
        int totalItems = 0;

        for (CartItem cartItem : cart.getCartItems()) {
            totalPrice += cartItem.getMrpPrice();
            totalDiscountedPrice += cartItem.getSellingPrice();
            totalItems += cartItem.getQuantity();
        }

        cart.setTotalMrpPrice(totalPrice);
        cart.setTotalItem(totalItems);
        cart.setTotalSellingPrice(totalDiscountedPrice);
        cart.setDiscount(calculateDiscountPercentage(totalPrice, totalDiscountedPrice));

        cartRepository.save(cart);

        return cart;
    }

    private int calculateDiscountPercentage(int mrpPrice, int sellingPrice) {
        if(mrpPrice <= 0) {
            return 0;
        }
//        double discount = mrpPrice - sellingPrice;
//        double discountPercentage = Math.round(discount * 100.0) / 100.0;
//
//        return (int) discountPercentage;
        double discount = ((double)(mrpPrice - sellingPrice) / mrpPrice) * 100;
        return (int) Math.round(discount);
    }


}
