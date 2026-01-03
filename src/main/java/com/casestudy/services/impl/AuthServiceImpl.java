package com.casestudy.services.impl;

import com.casestudy.config.JwtProvider;
import com.casestudy.domain.USER_ROLE;
import com.casestudy.modals.Cart;
import com.casestudy.modals.Seller;
import com.casestudy.modals.User;
import com.casestudy.modals.VerificationCode;
import com.casestudy.repository.CartRepository;
import com.casestudy.repository.SellerRepository;
import com.casestudy.repository.UserRepository;
import com.casestudy.repository.VerificationCodeRepository;
import com.casestudy.request.LoginRequest;
import com.casestudy.request.SignupRequest;
import com.casestudy.response.AuthResponse;
import com.casestudy.services.AuthService;
import com.casestudy.services.EmailService;
import com.casestudy.utils.OtpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.prefs.BackingStoreException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CartRepository cartRepository;
    private final JwtProvider jwtProvider;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;
    private final CustomUserServiceImpl customUserService;
    private final SellerRepository sellerRepository;

    @Override
    public String createUser(SignupRequest request) throws Exception {

        VerificationCode verificationCode = verificationCodeRepository.findByEmail(request.getEmail());

        if(verificationCode == null || !verificationCode.getOtp().equals(request.getOtp())) {
            throw new Exception("Wrong otp...");
        }


        User user = userRepository.findByEmail(request.getEmail());

        if(user == null) {
            User createUser = new User();
            createUser.setEmail(request.getEmail());
            createUser.setUsername(request.getUsername());
            createUser.setFullName(request.getFullName());
            createUser.setRole(USER_ROLE.ROLE_CUSTOMER);
            createUser.setMobile("9999999999");
//            createUser.setPassword(passwordEncoder.encode(request.getPassword()));
            createUser.setPassword(passwordEncoder.encode(request.getOtp()));
            userRepository.save(createUser);

            Cart cart = new Cart();
            cart.setUser(createUser);
            cartRepository.save(cart);
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(USER_ROLE.ROLE_CUSTOMER.toString()));

        Authentication authentication = new UsernamePasswordAuthenticationToken(request.getEmail(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        return jwtProvider.generateToken(authentication);
    }

    @Override
    public void sentLoginOtp(String email, USER_ROLE role) throws Exception {
        String SIGNING_PREFIX = "signing_";

        if(email.startsWith(SIGNING_PREFIX)) {
            email = email.substring(SIGNING_PREFIX.length());

            if(role.equals(USER_ROLE.ROLE_SELLER) ) {
                Seller seller = sellerRepository.findByEmail(email);

                if(seller == null) {
                    throw new Exception("seller not found...");
                }

            } else {
                System.out.println("email: " + email);
                User user = userRepository.findByEmail(email);

                if(user == null) {
                    throw new Exception("User not exists with provided email");
                }
            }
        }

        VerificationCode isExist = verificationCodeRepository.findByEmail(email);
        if(isExist != null) {
            verificationCodeRepository.delete(isExist);
        }

        String otp = OtpUtil.generateOtpCode();

        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setOtp(otp);
        verificationCode.setEmail(email);
        verificationCodeRepository.save(verificationCode);

        String subject = "Website gửi mã kích hoạt OTP";
        String body = "Mã kích hoạt OTP của bạn là: " + otp;

        emailService.sendVerificationOtpEmail(email, otp, subject, body);

    }

    @Override
    public AuthResponse loginOtp(LoginRequest request) throws Exception {
        String username = request.getEmail();
        String otp = request.getOtp();

        String SIGNING_PREFIX = "signing_";
        if (username.startsWith(SIGNING_PREFIX)) {
            username = username.substring(SIGNING_PREFIX.length());
        }

//        String SELLER_PREFIX = "seller_";
//        if (username.startsWith(SELLER_PREFIX)) {
//            username = username.substring(SELLER_PREFIX.length());
//        }

        Authentication authentication = authenticate(username, otp);
        SecurityContextHolder.getContext().setAuthentication(authentication);

//        assert authentication != null;
        String token = jwtProvider.generateToken(authentication);

        AuthResponse authResponse = new AuthResponse();
        authResponse.setToken(token);
        authResponse.setMessage("Login Success");

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        String roleName = authorities.isEmpty() ? null : authorities.iterator().next().getAuthority();

        authResponse.setRole(USER_ROLE.valueOf(roleName));
        return authResponse;
    }

    private Authentication authenticate(String username, String otp) throws BackingStoreException {
        UserDetails userDetails = customUserService.loadUserByUsername(username);
        if(userDetails == null) {
            throw new BackingStoreException("Invalid username");
        }

        VerificationCode verificationCode = verificationCodeRepository.findByEmail(username);

        if(verificationCode == null) {
            throw new BackingStoreException("Invalid verification code");
        }
        if(!verificationCode.getOtp().equals(otp)) {
            throw new BackingStoreException("Wrong otp...");
        }

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }
}
