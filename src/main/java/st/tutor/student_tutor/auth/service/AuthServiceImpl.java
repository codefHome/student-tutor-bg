package st.tutor.student_tutor.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import st.tutor.student_tutor.auth.dto.SignupRequest;
import st.tutor.student_tutor.auth.dto.SignupResponse;
import st.tutor.student_tutor.auth.dto.LoginRequest;
import st.tutor.student_tutor.auth.dto.TokensResponse;
import st.tutor.student_tutor.auth.dto.LoginResponse;
import st.tutor.student_tutor.auth.jwt.JwtService;
import st.tutor.student_tutor.user.User;
import st.tutor.student_tutor.user.repository.UserRepository;
import st.tutor.student_tutor.role.AppRole;
import st.tutor.student_tutor.role.repository.AppRoleRepository;
import java.util.Map;
import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AppRoleRepository roleRepository;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, AppRoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.roleRepository = roleRepository;
    }

    @Override
    public SignupResponse signup(SignupRequest req) {
        if (userRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists. Please use a different email or try logging in.");
        }

        // Ensure default USER role exists
        AppRole userRole = roleRepository.findByNameIgnoreCase("USER")
                .orElseGet(() -> roleRepository.save(AppRole.builder().name("USER").description("Default user role").build()));

        User user = User.builder()
                .email(req.email().toLowerCase())
                .passwordHash(passwordEncoder.encode(req.password()))
                .fullName(req.fullName())
                .educationLevel(req.educationLevel())
                .subjectsOfInterest(req.subjectsOfInterest())
                .role(userRole)
                .build();

        user = userRepository.save(user);

        return new SignupResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getEducationLevel(),
                user.getSubjectsOfInterest()
        );
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // Try exact email first, then lowercase
        User user = userRepository.findByEmail(request.email())
                .orElse(userRepository.findByEmail(request.email().toLowerCase())
                .orElse(userRepository.findByEmail(request.email().toUpperCase())
                .orElse(null)));

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password. Please check your credentials and try again.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password. Please check your credentials and try again.");
        }

        String access = jwtService.generateAccessToken(user.getEmail(), Map.of(
                "uid", user.getId().toString(),
                "name", user.getFullName(),
                "roles", user.getRole() != null ? List.of(user.getRole().getName()) : List.of()
        ));
        String refresh = jwtService.generateRefreshToken(user.getEmail());
        TokensResponse tokens = TokensResponse.bearer(access, refresh);
        return LoginResponse.fromTokensAndUser(
                tokens,
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getEducationLevel(),
                user.getSubjectsOfInterest(),
                user.getRole() != null ? List.of(user.getRole().getName()) : List.of()
        );
    }

    @Override
    public TokensResponse refresh(String refreshToken) {
        if (!jwtService.isTokenValid(refreshToken) || !jwtService.isRefreshToken(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your session has expired. Please log in again to continue.");
        }
        String subject = jwtService.extractSubject(refreshToken);
        // Optionally verify the subject still exists
        User user = userRepository.findByEmail(subject)
                .orElse(userRepository.findByEmail(subject.toLowerCase())
                .orElse(userRepository.findByEmail(subject.toUpperCase())
                .orElse(null)));

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your account is no longer available. Please contact support or create a new account.");
        }

        String access = jwtService.generateAccessToken(user.getEmail(), Map.of(
                "uid", user.getId().toString(),
                "name", user.getFullName(),
                "roles", user.getRole() != null ? List.of(user.getRole().getName()) : List.of()
        ));
        String newRefresh = jwtService.generateRefreshToken(user.getEmail());
        return TokensResponse.bearer(access, newRefresh);
    }
}
