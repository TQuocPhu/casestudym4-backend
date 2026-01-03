package com.casestudy.services;

import com.casestudy.modals.Address;
import com.casestudy.modals.User;

public interface UserService {

    User findUserByJwtToken(String jwtToken) throws Exception;

    User findUserByEmail(String email) throws Exception;

    User addAddress(User user, Address address);
}
