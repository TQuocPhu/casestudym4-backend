package com.casestudy.services.impl;

import com.casestudy.config.JwtProvider;
import com.casestudy.modals.Address;
import com.casestudy.modals.User;
import com.casestudy.repository.UserRepository;
import com.casestudy.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.prefs.BackingStoreException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    @Override
    public User findUserByJwtToken(String jwtToken) throws Exception {
        String email = jwtProvider.getEmailFromJwtToken(jwtToken);

        return this.findUserByEmail(email);
    }

    @Override
    public User findUserByEmail(String email) throws Exception {

        User user = userRepository.findByEmail(email);
        if(user == null) {
            throw new Exception("User not found with email: " + email);
        }
        return user;
    }

    @Override
    public User addAddress(User user, Address address) {
        user.getAddresses().add(address);
        return userRepository.save(user);
    }
}
