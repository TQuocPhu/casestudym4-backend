package com.casestudy.services;

import com.casestudy.modals.Product;
import com.casestudy.modals.User;
import com.casestudy.modals.Wishlist;

public interface WishlistService {
    Wishlist createWishList(User user);
    Wishlist getWishListByUserId(User user);
    Wishlist addProductToWishlist(User user, Product product);
}
