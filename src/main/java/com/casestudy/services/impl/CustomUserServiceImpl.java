package com.casestudy.services.impl;

import com.casestudy.domain.AccountStatus;
import com.casestudy.domain.USER_ROLE;
import com.casestudy.modals.Seller;
import com.casestudy.modals.User;
import com.casestudy.repository.SellerRepository;
import com.casestudy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;
    private static final String SELLER_PREFIX = "seller_";
    private final SellerRepository sellerRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Seller seller = sellerRepository.findByEmail(username);
        if(seller != null) {

            if (!seller.isEmailVerified()) {
                throw new UsernameNotFoundException(
                        "Seller email is not verified"
                );
            }

//            if (seller.getAccountStatus() != AccountStatus.ACTIVE) {
//                throw new UsernameNotFoundException(
//                        "Seller account is not active"
//                );
//            }

            return buildUserDetails(
                    seller.getEmail(),
                    seller.getPassword(),
                    seller.getRole()
            );
        }

        User user = userRepository.findByEmail(username);
        if (user != null) {
            return buildUserDetails(
                    user.getEmail(),
                    user.getPassword(),
                    user.getRole()
            );
        }


//        if(username.startsWith(SELLER_PREFIX)){
//            String actualUsername = username.substring(SELLER_PREFIX.length());
//            Seller seller = sellerRepository.findByEmail(actualUsername);
//
//            if(seller != null){
//                return buildUserDetails(seller.getEmail(), seller.getPassword(), seller.getRole());
//            }
//        } else {
//            User user = userRepository.findByEmail(username);
//            if(user != null){
//                return buildUserDetails(user.getEmail(), user.getPassword(), user.getRole());
//            }
//        }
        throw new UsernameNotFoundException("User or seller not found with email: " + username);
    }

    private UserDetails buildUserDetails(String email, String password, USER_ROLE role) {
        if(role == null) {
            role = USER_ROLE.ROLE_CUSTOMER;
        }
        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();
        grantedAuthorities.add(new SimpleGrantedAuthority(role.toString()));

        return new org.springframework.security.core.userdetails.User(
                email,
                password,
                grantedAuthorities
        );
    }
}
