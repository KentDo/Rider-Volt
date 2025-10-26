package team.five.evstationbasedrentalsystem.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;

import java.util.Collection;
import java.util.Collections;

public class CustomAccountPrincipal implements UserDetails {
    private final Long id;
    private final String email;
    private final String password;
    private final AccountRole role;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomAccountPrincipal(Account account) {
        this.id = account.getId();
        this.email = account.getEmail();
        this.password = account.getPassword();
        this.role = account.getRole();

        // Convert role to Spring Security Authority
        String authorityString = "ROLE_" + account.getRole().name();
        this.authorities = Collections.singletonList(new SimpleGrantedAuthority(authorityString));
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public AccountRole getRole() {
        return role;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
