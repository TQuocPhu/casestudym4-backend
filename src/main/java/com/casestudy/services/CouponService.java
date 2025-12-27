package com.casestudy.services;

import com.casestudy.modals.Cart;
import com.casestudy.modals.Coupon;
import com.casestudy.modals.User;

import java.util.List;

public interface CouponService {
    Cart applyCoupon(String code, double orderValue, User user) throws Exception;

    Cart removeCoupon(String code, User user);

    Coupon findCouponById(Long id);

    Coupon createCoupon(Coupon coupon);

    List<Coupon> findAllCoupons();

    void deleteCouponById(Long id);
}
