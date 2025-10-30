package st.tutor.student_tutor.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import st.tutor.student_tutor.common.ApiResponse;
import st.tutor.student_tutor.role.dto.RoleResponse;
import st.tutor.student_tutor.user.service.AdminUserRoleService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users/{userId}/roles")
public class AdminUserRoleController {

    private final AdminUserRoleService service;

    public AdminUserRoleController(AdminUserRoleService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RoleResponse>>> list(@PathVariable UUID userId) {
        List<RoleResponse> roles = service.listUserRoles(userId);
        return ResponseEntity.ok(ApiResponse.success(roles, "User roles retrieved successfully"));
    }

    @PostMapping("/{roleId}")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> grant(@PathVariable UUID userId, @PathVariable UUID roleId) {
        List<RoleResponse> roles = service.grantRole(userId, roleId);
        return ResponseEntity.ok(ApiResponse.success(roles, "Role granted to user successfully"));
    }

    @DeleteMapping("/{roleId}")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> revoke(@PathVariable UUID userId, @PathVariable UUID roleId) {
        List<RoleResponse> roles = service.revokeRole(userId, roleId);
        return ResponseEntity.ok(ApiResponse.success(roles, "Role revoked from user successfully"));
    }
}
