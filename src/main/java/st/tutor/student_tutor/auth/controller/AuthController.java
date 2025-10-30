package st.tutor.student_tutor.auth.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import st.tutor.student_tutor.auth.dto.SignupRequest;
import st.tutor.student_tutor.auth.dto.SignupResponse;
import st.tutor.student_tutor.auth.service.AuthService;
import st.tutor.student_tutor.auth.dto.LoginRequest;
import st.tutor.student_tutor.auth.dto.RefreshRequest;
import st.tutor.student_tutor.auth.dto.TokensResponse;
import st.tutor.student_tutor.auth.dto.LoginResponse;
import st.tutor.student_tutor.common.ApiResponse;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>> signup(@RequestBody @Valid SignupRequest req) {
        SignupResponse res = authService.signup(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(res, "Account created successfully. You can now log in."));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest req) {
        LoginResponse res = authService.login(req);
        return ResponseEntity.ok(ApiResponse.success(res, "Login successful. Welcome back!"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokensResponse>> refresh(@RequestBody @Valid RefreshRequest req) {
        TokensResponse res = authService.refresh(req.refreshToken());
        return ResponseEntity.ok(ApiResponse.success(res, "Tokens refreshed successfully"));
    }
}
