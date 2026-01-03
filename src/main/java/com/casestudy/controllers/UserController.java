package com.casestudy.controllers;

import com.casestudy.domain.USER_ROLE;
import com.casestudy.modals.User;
import com.casestudy.request.SignupRequest;
import com.casestudy.response.AuthResponse;
import com.casestudy.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users/profile")
    public ResponseEntity<User> createUserHandler(@RequestHeader("Authorization") String jwt) throws Exception {

        User user = userService.findUserByJwtToken(jwt);

        return ResponseEntity.ok(user);
    }

    @PatchMapping("/users/addresses")
    public ResponseEntity<User> updateUserAddressHandler(
            @RequestHeader("Authorization") String jwt,
            @RequestBody com.casestudy.modals.Address address) throws Exception {

        User user = userService.findUserByJwtToken(jwt);
        // Giả sử trong UserService bạn có hàm addAddress
        User updatedUser = userService.addAddress(user, address);

        return ResponseEntity.ok(updatedUser);
    }
}
