package com.casestudy.services;

import com.casestudy.modals.User;

public interface UserService {

    User findUserByJwtToken(String jwtToken) throws Exception;

    User findUserByEmail(String email) throws Exception;
}
