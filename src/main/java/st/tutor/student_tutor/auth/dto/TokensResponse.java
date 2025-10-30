package st.tutor.student_tutor.auth.dto;

public record TokensResponse(
        String accessToken,
        String refreshToken,
        String tokenType
) {
    public static TokensResponse bearer(String accessToken, String refreshToken) {
        return new TokensResponse(accessToken, refreshToken, "Bearer");
    }
}
