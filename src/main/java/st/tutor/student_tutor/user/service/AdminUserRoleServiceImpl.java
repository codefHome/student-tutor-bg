package st.tutor.student_tutor.user.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import st.tutor.student_tutor.role.AppRole;
import st.tutor.student_tutor.role.dto.RoleResponse;
import st.tutor.student_tutor.role.repository.AppRoleRepository;
import st.tutor.student_tutor.user.User;
import st.tutor.student_tutor.user.repository.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
public class AdminUserRoleServiceImpl implements AdminUserRoleService {

    private final UserRepository userRepository;
    private final AppRoleRepository roleRepository;

    public AdminUserRoleServiceImpl(UserRepository userRepository, AppRoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    private static RoleResponse toDto(AppRole r) {
        return new RoleResponse(r.getId(), r.getName(), r.getDescription());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> listUserRoles(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The requested user could not be found. They may have been deleted or never existed."));
        return user.getRole() != null ? List.of(toDto(user.getRole())) : List.of();
    }

    @Override
    @Transactional
    public List<RoleResponse> grantRole(UUID userId, UUID roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The requested user could not be found. They may have been deleted or never existed."));
        AppRole role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The requested role could not be found. It may have been deleted or never existed."));
        
        // First remove any existing role, then assign the new role
        user.setRole(null); // Clear existing role
        user.setRole(role); // Assign new role
        userRepository.save(user);
        
        return user.getRole() != null ? List.of(toDto(user.getRole())) : List.of();
    }

    @Override
    @Transactional
    public List<RoleResponse> revokeRole(UUID userId, UUID roleId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The requested user could not be found. They may have been deleted or never existed."));
        
        // Verify the role exists
        roleRepository.findById(roleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "The requested role could not be found. It may have been deleted or never existed."));
        
        // Only revoke if the user currently has this role
        if (user.getRole() != null && user.getRole().getId().equals(roleId)) {
            // Get or create default USER role
            AppRole defaultUserRole = roleRepository.findByNameIgnoreCase("USER")
                    .orElseGet(() -> roleRepository.save(AppRole.builder()
                            .name("USER")
                            .description("Default user role")
                            .build()));
            
            // Assign default USER role instead of removing role completely
            user.setRole(defaultUserRole);
            userRepository.save(user);
        }
        
        return user.getRole() != null ? List.of(toDto(user.getRole())) : List.of();
    }
}
