package team.five.evstationbasedrentalsystem.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import team.five.evstationbasedrentalsystem.entity.Staff;

import java.util.Collection;
import java.util.Collections;

public class CustomStaffPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomStaffPrincipal(Staff staff) {
        this.id = staff.getId();
        this.email = staff.getEmail();
        this.password = staff.getPassword();
        this.authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_STAFF"));
    }

    public Long getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
