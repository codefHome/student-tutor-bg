package st.tutor.student_tutor.role.service;

import st.tutor.student_tutor.role.dto.RoleRequest;
import st.tutor.student_tutor.role.dto.RoleResponse;

import java.util.List;
import java.util.UUID;

public interface RoleService {
    RoleResponse create(RoleRequest req);
    RoleResponse update(UUID id, RoleRequest req);
    void delete(UUID id);
    RoleResponse get(UUID id);
    List<RoleResponse> list();
}
