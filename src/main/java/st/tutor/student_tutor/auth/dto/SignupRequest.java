package st.tutor.student_tutor.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import st.tutor.student_tutor.user.EducationLevel;

import java.util.List;

public record SignupRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotBlank String fullName,
        @NotNull EducationLevel educationLevel,
        @NotNull @NotEmpty List<@NotBlank String> subjectsOfInterest
) {}
