package st.tutor.student_tutor.role.dto;

import java.util.UUID;

public record RoleResponse(
        UUID id,
        String name,
        String description
) {}
