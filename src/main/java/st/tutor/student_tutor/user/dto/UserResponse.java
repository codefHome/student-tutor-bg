package st.tutor.student_tutor.user.dto;

import st.tutor.student_tutor.user.EducationLevel;

import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String fullName,
        EducationLevel educationLevel,
        List<String> subjectsOfInterest
) {}
