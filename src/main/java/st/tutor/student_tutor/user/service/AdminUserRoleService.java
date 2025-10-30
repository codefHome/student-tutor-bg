package st.tutor.student_tutor.user.service;

import st.tutor.student_tutor.role.dto.RoleResponse;

import java.util.List;
import java.util.UUID;

public interface AdminUserRoleService {
    List<RoleResponse> listUserRoles(UUID userId);
    List<RoleResponse> grantRole(UUID userId, UUID roleId);
    List<RoleResponse> revokeRole(UUID userId, UUID roleId);
}
