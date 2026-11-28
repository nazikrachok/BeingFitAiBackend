package org.example.beingfiraibackend.identity.service;


import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.identity.models.response.UserResponse;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.models.request.SignUpRequest;
import org.example.beingfiraibackend.identity.repository.UserRepository;
import org.example.beingfiraibackend.identity.security.UserDetailsImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;


    public List<UserResponse> getAllUsers() {
        return repository.findAll()
                .stream()
                .map( user -> new UserResponse(
                        user.getId(),
                        user.getEmail(),
                        user.getFirstname(),
                        user.getLastname(),
                        user.isEnabled()
                ))
                .toList();
    }

//    public UserResponse createUser(CreateUserRequest request) {
//        if (repository.existsByEmail(request.email())) {
//            throw new ResponseStatusException(
//                    HttpStatus.CONFLICT,"User with this email already exists"
//            );
//        }
//        User user = new User();
//        user.setEmail(request.email());
//        user.setPassword(
//                passwordEncoder.encode(request.password())
//        );
//        user.setFirstname(request.first_name());
//        user.setLastname(request.last_name());
//
//        User savedUser = repository.save(user);
//
//        return new UserResponse(
//                savedUser.getId(),
//                savedUser.getEmail(),
//                savedUser.getFirstname(),
//                savedUser.getLastname(),
//                savedUser.isEnabled()
//        );
//    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = repository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(
                String.format("User with email '%s' not found",email)
        ));
        return UserDetailsImpl.build(user);
    }

    public void register(SignUpRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if(repository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"User with this email already exists");
        }
        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);

        repository.save(user);
    }
}
