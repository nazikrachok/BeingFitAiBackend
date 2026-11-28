package org.example.beingfiraibackend.identity.security;

import java.util.Collections;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class JwtAuthenticationToken extends AbstractAuthenticationToken {

    private final Object principal;
    private final String token;

    public JwtAuthenticationToken(String token) {
        super(Collections.emptyList());
        this.token = token;
        this.principal=null;
    }

    public JwtAuthenticationToken(
            UserDetails userDetails,
            Collection<? extends GrantedAuthority> authorities
    ) {
        super(authorities);
        this.principal = userDetails;
        this.token=null;
        super.setAuthenticated(true);
    }

    @Override
    public @Nullable Object getCredentials() {
        return token;
    }

    @Override
    public @Nullable Object getPrincipal() {
        return principal;
    }

    @Override
    public void setAuthenticated(boolean authenticated) {
        if(authenticated){
            throw new IllegalArgumentException(
                    "Cannot set token to trusted - use constructor instead"
            );
        }
        super.setAuthenticated(false);
    }
}
