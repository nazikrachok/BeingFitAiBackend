    package org.example.beingfiraibackend.identity.security;

    import io.jsonwebtoken.JwtException;
    import lombok.RequiredArgsConstructor;
    import org.example.beingfiraibackend.identity.service.UserService;
    import org.jspecify.annotations.Nullable;
    import org.springframework.security.authentication.*;
    import org.springframework.security.core.Authentication;
    import org.springframework.security.core.AuthenticationException;
    import org.springframework.security.core.userdetails.UserDetails;
    import org.springframework.security.core.userdetails.UsernameNotFoundException;
    import org.springframework.stereotype.Component;

    import java.lang.Object;

//    @Component
    @RequiredArgsConstructor
    public class JwtAuthentificationProvider implements AuthenticationProvider {

        private final JwtCore jwtCore;
        private final UserService userService;


        @Override
        public @Nullable Authentication authenticate(Authentication authentication) throws AuthenticationException {
            if (!(authentication instanceof JwtAuthenticationToken)){
                throw new BadCredentialsException("Unsupported authentification token");
            }
            Object credentials = authentication.getCredentials();

            if (!(credentials instanceof String auth) || auth.isBlank()) {
                throw new BadCredentialsException("Invalid JWT");
            }
            String email;
            try {
                email = jwtCore.getEmailFromJwt(auth);
            } catch (JwtException | IllegalArgumentException e) {
                throw new BadCredentialsException("Bad Credential", e);
            }
            UserDetails user = null;
            try {
                user = userService.loadUserByUsername(email);
            } catch (UsernameNotFoundException e) {
                throw new BadCredentialsException("Bad Credentials",e);
            }

            if (!user.isEnabled()) {
                throw new DisabledException("User account is disabled");
            }
            if (!user.isAccountNonLocked()) {
                throw new LockedException("User account is locked");
            }
            if (!user.isAccountNonExpired()) {
                throw new AccountExpiredException("User account is expired");
            }

            return new JwtAuthenticationToken(user, user.getAuthorities());
        }

        @Override
        public boolean supports(Class<?> authentication) {
            return JwtAuthenticationToken.class.isAssignableFrom(authentication);
        }
    }
