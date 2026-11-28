package org.example.beingfiraibackend.identity.controller;

import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.identity.models.response.UserResponse;
import org.example.beingfiraibackend.identity.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

//    @PostMapping
//    public ResponseEntity<UserResponse> saveNewUser(
//            @Valid @RequestBody CreateUserRequest request
//    ) {
//        UserResponse user = userService.createUser(request);
//        return ResponseEntity.status(HttpStatus.CREATED).body(user);
//    }
}
