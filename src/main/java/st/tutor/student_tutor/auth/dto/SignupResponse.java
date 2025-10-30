package st.tutor.student_tutor.auth.dto;

import st.tutor.student_tutor.user.EducationLevel;

import java.util.List;
import java.util.UUID;

public record SignupResponse(
        UUID id,
        String email,
        String fullName,
        EducationLevel educationLevel,
        List<String> subjectsOfInterest
) {}
