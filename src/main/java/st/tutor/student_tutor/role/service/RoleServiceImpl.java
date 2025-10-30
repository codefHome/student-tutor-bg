package st.tutor.student_tutor.role.service;

import st.tutor.student_tutor.role.AppRole;
import st.tutor.student_tutor.role.repository.AppRoleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import st.tutor.student_tutor.role.dto.RoleRequest;
import st.tutor.student_tutor.role.dto.RoleResponse;

import java.util.List;
import java.util.UUID;

@Service
public class RoleServiceImpl implements RoleService {

    private final AppRoleRepository repo;

    public RoleServiceImpl(AppRoleRepository repo) {
        this.repo = repo;
    }

    private static RoleResponse toDto(AppRole r) {
        return new RoleResponse(r.getId(), r.getName(), r.getDescription());
    }

    @Override
    @Transactional
    public RoleResponse create(RoleRequest req) {
        if (repo.existsByNameIgnoreCase(req.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A role with this name already exists. Please choose a different name.");
        }
        AppRole role = AppRole.builder()
                .name(req.name().trim().toUpperCase())
                .description(req.description())
                .build();
        role = repo.save(role);
        return toDto(role);
    }

    @Override
    @Transactional
    public RoleResponse update(UUID id, RoleRequest req) {
        AppRole role = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The requested role could not be found. It may have been deleted or never existed."));
        String newName = req.name().trim().toUpperCase();
        if (!role.getName().equalsIgnoreCase(newName) && repo.existsByNameIgnoreCase(newName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This role name is already in use. Please choose a different name.");
        }
        role.setName(newName);
        role.setDescription(req.description());
        return toDto(repo.save(role));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "The role you're trying to delete could not be found. It may have already been deleted.");
        }
        repo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse get(UUID id) {
        return repo.findById(id).map(RoleServiceImpl::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The requested role could not be found. It may have been deleted or never existed."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> list() {
        return repo.findAll().stream().map(RoleServiceImpl::toDto).toList();
    }
}
