package com.casestudy.services.impl;

import com.casestudy.modals.Cart;
import com.casestudy.modals.Coupon;
import com.casestudy.modals.User;
import com.casestudy.repository.CartRepository;
import com.casestudy.repository.CouponRepository;
import com.casestudy.repository.UserRepository;
import com.casestudy.services.CouponService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    @Override
    public Cart applyCoupon(String code, double orderValue, User user) throws Exception {
        Coupon coupon = couponRepository.findByCode(code);

        Cart cart = cartRepository.findByUserId(user.getId());

        if(coupon==null){
            throw new Exception("coupon not valid");
        }

        if(user.getUsedCoupons().contains(coupon)){
            throw new Exception("coupon already used");
        }

        if(orderValue < coupon.getMinimumOrderValue()) {
            throw new Exception("valid for minium order value " + coupon.getMinimumOrderValue());
        }

        if(coupon.isActive() &&
                LocalDate.now().isAfter(coupon.getValidityStartDate()) &&
                LocalDate.now().isBefore(coupon.getValidityEndDate())) {

            user.getUsedCoupons().add(coupon);
            userRepository.save(user);

            double discountedPrice = (cart.getTotalSellingPrice() * coupon.getDiscountPercentage()) / 100;

            cart.setTotalSellingPrice(cart.getTotalSellingPrice() - discountedPrice);
            cart.setCouponCode(code);
            cartRepository.save(cart);

            return cart;
        }
        throw new Exception("coupon is invalid");
    }

    @Override
    public Cart removeCoupon(String code, User user) {
        Coupon coupon =  couponRepository.findByCode(code);

        if(coupon==null){
            throw new EntityNotFoundException("coupon not found...");
        }

        Cart cart = cartRepository.findByUserId(user.getId());

        double discountedPrice = (cart.getTotalSellingPrice() * coupon.getDiscountPercentage()) / 100;

        cart.setTotalSellingPrice(cart.getTotalSellingPrice() + discountedPrice);

        cart.setCouponCode(null);

        return cartRepository.save(cart);
    }

    @Override
    public Coupon findCouponById(Long id) {
        return couponRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("coupon not found..."));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public Coupon createCoupon(Coupon coupon) {
        return couponRepository.save(coupon);
    }

    @Override
    public List<Coupon> findAllCoupons() {
        return couponRepository.findAll();
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCouponById(Long id) {
        Coupon coupon = findCouponById(id);
        couponRepository.delete(coupon);
    }
}
