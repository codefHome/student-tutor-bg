package st.tutor.student_tutor.auth.dto;

import st.tutor.student_tutor.user.EducationLevel;

import java.util.List;
import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        UUID id,
        String email,
        String fullName,
        EducationLevel educationLevel,
        List<String> subjectsOfInterest,
        List<String> roles
) {
    public static LoginResponse fromTokensAndUser(TokensResponse tokens,
                                                  UUID id,
                                                  String email,
                                                  String fullName,
                                                  EducationLevel educationLevel,
                                                  List<String> subjectsOfInterest,
                                                  List<String> roles) {
        return new LoginResponse(
                tokens.accessToken(),
                tokens.refreshToken(),
                tokens.tokenType(),
                id,
                email,
                fullName,
                educationLevel,
                subjectsOfInterest,
                roles
        );
    }
}
