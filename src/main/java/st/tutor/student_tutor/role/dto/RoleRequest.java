package st.tutor.student_tutor.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleRequest(
        @NotBlank @Size(max = 64) String name,
        @Size(max = 255) String description
) {}
