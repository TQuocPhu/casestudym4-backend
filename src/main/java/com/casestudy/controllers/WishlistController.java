package com.casestudy.controllers;

import com.casestudy.exceptions.ProductException;
import com.casestudy.modals.Product;
import com.casestudy.modals.User;
import com.casestudy.modals.Wishlist;
import com.casestudy.repository.WishlistRepository;
import com.casestudy.services.ProductService;
import com.casestudy.services.UserService;
import com.casestudy.services.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/wishlist")
public class WishlistController {
    private final WishlistService wishlistService;
    private final UserService userService;
    private final ProductService productService;

    @GetMapping()
    public ResponseEntity<Wishlist> getWishlistByUserId(
            @RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        Wishlist wishlist = wishlistService.getWishListByUserId(user);

        return new ResponseEntity<>(wishlist, HttpStatus.OK);
    }

    @PostMapping("/add-product/{productId}")
    public ResponseEntity<Wishlist> addProductToWishlist(
            @PathVariable Long productId,
            @RequestHeader("Authorization") String jwt
    ) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        Product product = productService.findProductById(productId);

        Wishlist wishlist = wishlistService.addProductToWishlist(
                user,
                product
        );

        return new ResponseEntity<>(wishlist, HttpStatus.OK);
    }
}
