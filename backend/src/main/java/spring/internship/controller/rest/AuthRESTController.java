package spring.internship.controller.rest;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import spring.internship.dto.CurrentUserDto;
import spring.internship.dto.LoginRequest;
import spring.internship.dto.LoginResponse;
import spring.internship.security.JwtUtil;

@RestController
@RequestMapping("/api/auth")
public class AuthRESTController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthRESTController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    // Vérifier le mot de passe et retourner un jeton JWT
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        List<String> roles = roles(authentication);
        if (!roles.contains("TEACHER") && !roles.contains("STUDENT")) {
            throw new AccessDeniedException("Administrators sign in on the administration site");
        }
        String username = authentication.getName();
        return new LoginResponse(jwtUtil.generateToken(username), username, roles);
    }

    // Informations de l'utilisateur courant
    @GetMapping("/me")
    public CurrentUserDto me(Authentication authentication) {
        return new CurrentUserDto(authentication.getName(), roles(authentication));
    }

    private List<String> roles(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replaceFirst("^ROLE_", ""))
                .toList();
    }
}
