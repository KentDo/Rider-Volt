package team.five.evstationbasedrentalsystem.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import team.five.evstationbasedrentalsystem.entity.Staff;
import team.five.evstationbasedrentalsystem.entity.User;
import team.five.evstationbasedrentalsystem.repository.StaffRepository;
import team.five.evstationbasedrentalsystem.repository.UserRepository;
import team.five.evstationbasedrentalsystem.security.CustomStaffPrincipal;
import team.five.evstationbasedrentalsystem.security.CustomUserPrincipal;
import team.five.evstationbasedrentalsystem.util.JwtUtil;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final StaffRepository staffRepository;
    private final AppProperties appProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    // Constructor injection instead of @RequiredArgsConstructor
    public JwtAuthFilter(JwtUtil jwtUtil, UserRepository userRepository, StaffRepository staffRepository, AppProperties appProperties) {
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
        this.staffRepository = staffRepository;
        this.appProperties = appProperties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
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

                if (subject != null && subject.startsWith("STAFF:")) {
                    String email = subject.substring("STAFF:".length());
                    Staff staff = staffRepository.findByEmail(email)
                            .orElseThrow(() -> new UsernameNotFoundException("Staff not found: " + email));
                    CustomStaffPrincipal principal = new CustomStaffPrincipal(staff);

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    String email = subject;
                    User user = userRepository.findByEmail(email)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
                    CustomUserPrincipal principal = new CustomUserPrincipal(user);

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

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
