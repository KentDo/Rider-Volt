package team.five.evstationbasedrentalsystem.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import team.five.evstationbasedrentalsystem.entity.Account;
import team.five.evstationbasedrentalsystem.enums.AccountRole;
import team.five.evstationbasedrentalsystem.repository.AccountRepository;
import team.five.evstationbasedrentalsystem.security.CustomAccountPrincipal;
import team.five.evstationbasedrentalsystem.util.JwtUtil;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final AccountRepository accountRepository;
    private final AppProperties appProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthFilter(JwtUtil jwtUtil, AccountRepository accountRepository, AppProperties appProperties) {
        this.jwtUtil = jwtUtil;
        this.accountRepository = accountRepository;
        this.appProperties = appProperties;
    }

    @Override
protected boolean shouldNotFilter(HttpServletRequest request) {
    // Bỏ qua mọi preflight
    if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
        return true;
    }
    String path = request.getRequestURI();
    return appProperties.getSecurity().getPermitAllEndpoints().stream()
            .anyMatch(pattern -> pathMatcher.match(pattern, path));
}

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                System.out.println(">>> JWT raw token: " + token);

                String subject = jwtUtil.getEmailFromToken(token);
                System.out.println(">>> Subject from token: " + subject);

                AccountRole role;
                String email;

                if (subject.startsWith("STAFF:")) {
                    email = subject.substring("STAFF:".length());
                    role = AccountRole.STAFF;
                } else if (subject.startsWith("RENTER:")) {
                    email = subject.substring("RENTER:".length());
                    role = AccountRole.RENTER;
                } else if (subject.startsWith("ADMIN:")) {
                    email = subject.substring("ADMIN:".length());
                    role = AccountRole.ADMIN;
                } else {
                    // Backward compatibility for tokens without prefix
                    email = subject;
                    role = AccountRole.RENTER; // Default to RENTER for old tokens
                }

                Account account = accountRepository.findByEmailAndRole(email, role.name())
                        .orElseThrow(() -> new UsernameNotFoundException("Account not found: " + email));
                System.out.printf(">>> Authenticated account %s with id %s%n", email, account.getId());

                CustomAccountPrincipal principal = new CustomAccountPrincipal(account);

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);

            } catch (Exception e) {
                System.out.println(">>> JWT validation failed: " + e.getMessage());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        } else {
            System.out.println(">>> No Authorization header found");
        }

        chain.doFilter(request, response);
    }
}
