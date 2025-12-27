package com.casestudy.controllers;

import com.casestudy.exceptions.ProductException;
import com.casestudy.modals.Cart;
import com.casestudy.modals.CartItem;
import com.casestudy.modals.Product;
import com.casestudy.modals.User;
import com.casestudy.request.AddItemRequest;
import com.casestudy.response.ApiResponse;
import com.casestudy.services.CartItemService;
import com.casestudy.services.CartService;
import com.casestudy.services.ProductService;
import com.casestudy.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final CartItemService cartItemService;
    private final UserService userService;
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Cart> findUserCartHandler(
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        Cart cart = cartService.findUserCart(user);

        System.out.println("cart: " + cart.getUser().getEmail());

        return new ResponseEntity<>(cart, HttpStatus.OK);
    }

    @PutMapping("/add")
    public ResponseEntity<CartItem> addItemToCart(
            @RequestBody AddItemRequest request,
            @RequestHeader("Authorization") String jwt) throws Exception, ProductException
    {
        User user = userService.findUserByJwtToken(jwt);
        Product product = productService.findProductById(request.getProductId());

        CartItem item = cartService.addCartItem(
                user,
                product,
                request.getSize(),
                request.getQuantity()
        );

        ApiResponse res = new ApiResponse();
        res.setMessage("Item Added to cart successfully!");

        return new ResponseEntity<>(item, HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/item/{cartItemId}")
    public ResponseEntity<ApiResponse> deleteCartItemHandler(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long cartItemId) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        cartItemService.removeCartItem(user.getId(), cartItemId);

        ApiResponse res = new ApiResponse();
        res.setMessage("Item deleted from cart successfully!");

        return new ResponseEntity<>(res, HttpStatus.ACCEPTED);
    }

    @PutMapping("/item/{cartItemId}")
    public ResponseEntity<CartItem> updateCartItemHandler(
            @PathVariable Long cartItemId,
            @RequestHeader("Authorization") String jwt,
            @RequestBody CartItem cartItem) throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        CartItem updatedCartItem = null;

        if(cartItem.getQuantity() > 0) {
            updatedCartItem = cartItemService.updateCartItem(
                    user.getId(),
                    cartItemId,
                    cartItem);
        }

        return new ResponseEntity<>(updatedCartItem, HttpStatus.ACCEPTED);
    }
}
