package org.example.beingfiraibackend.identity.service;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.identity.entity.User;
import org.example.beingfiraibackend.identity.models.request.SignUpRequest;
import org.example.beingfiraibackend.identity.models.request.UpdateUserProfileRequest;
import org.example.beingfiraibackend.identity.models.response.UserProfileResponse;
import org.example.beingfiraibackend.identity.models.response.UserResponse;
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
import java.util.NoSuchElementException;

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

    public User getByEmail(String email) {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return repository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NoSuchElementException("User not found with email: " + normalizedEmail));
    }

    public UserProfileResponse getProfile(String email) {
        return toProfileResponse(getByEmail(email));
    }

    @Transactional
    public UserProfileResponse updateProfile(String email, UpdateUserProfileRequest request) {
        User user = getByEmail(email);

        if (request.getFirstName() != null) {
            user.setFirstname(request.getFirstName().trim());
        }
        if (request.getLastName() != null) {
            user.setLastname(request.getLastName().trim());
        }
        if (request.getCaloriesGoal() != null) {
            user.setCaloriesGoal(request.getCaloriesGoal());
        }
        if (request.getWaterGoalLiters() != null) {
            user.setWaterGoalLiters(request.getWaterGoalLiters());
        }

        User saved = repository.save(user);
        return toProfileResponse(saved);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        User user = repository.findByEmail(normalizedEmail).orElseThrow(() -> new UsernameNotFoundException(
                String.format("User with email '%s' not found", normalizedEmail)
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

    private UserProfileResponse toProfileResponse(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstname(),
                user.getLastname(),
                user.getCaloriesGoal(),
                user.getWaterGoalLiters()
        );
    }
}
