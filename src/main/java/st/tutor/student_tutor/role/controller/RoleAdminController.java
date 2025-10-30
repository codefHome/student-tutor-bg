package st.tutor.student_tutor.role.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import st.tutor.student_tutor.common.ApiResponse;
import st.tutor.student_tutor.role.dto.RoleRequest;
import st.tutor.student_tutor.role.dto.RoleResponse;
import st.tutor.student_tutor.role.service.RoleService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/roles")
public class RoleAdminController {

    private final RoleService service;

    public RoleAdminController(RoleService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RoleResponse>> create(@RequestBody @Valid RoleRequest req) {
        RoleResponse res = service.create(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(res, "Role created successfully"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RoleResponse>> update(@PathVariable UUID id, @RequestBody @Valid RoleRequest req) {
        RoleResponse res = service.update(id, req);
        return ResponseEntity.ok(ApiResponse.updated(res, "Role updated successfully"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.deleted("Role deleted successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RoleResponse>> get(@PathVariable UUID id) {
        RoleResponse res = service.get(id);
        return ResponseEntity.ok(ApiResponse.success(res, "Role retrieved successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RoleResponse>>> list() {
        List<RoleResponse> res = service.list();
        return ResponseEntity.ok(ApiResponse.success(res, "Roles retrieved successfully"));
    }
}
