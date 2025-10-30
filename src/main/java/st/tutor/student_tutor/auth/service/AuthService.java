package st.tutor.student_tutor.auth.service;

import st.tutor.student_tutor.auth.dto.SignupRequest;
import st.tutor.student_tutor.auth.dto.SignupResponse;
import st.tutor.student_tutor.auth.dto.LoginRequest;
import st.tutor.student_tutor.auth.dto.TokensResponse;
import st.tutor.student_tutor.auth.dto.LoginResponse;

public interface AuthService {
    SignupResponse signup(SignupRequest request);
    LoginResponse login(LoginRequest request);
    TokensResponse refresh(String refreshToken);
}
