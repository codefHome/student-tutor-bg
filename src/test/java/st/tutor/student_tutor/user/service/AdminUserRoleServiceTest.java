package st.tutor.student_tutor.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import st.tutor.student_tutor.role.AppRole;
import st.tutor.student_tutor.role.dto.RoleResponse;
import st.tutor.student_tutor.role.repository.AppRoleRepository;
import st.tutor.student_tutor.user.EducationLevel;
import st.tutor.student_tutor.user.User;
import st.tutor.student_tutor.user.repository.UserRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminUserRoleServiceTest {

    @Autowired
    private AdminUserRoleService adminUserRoleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppRoleRepository roleRepository;

    private User testUser;
    private AppRole userRole;
    private AppRole adminRole;

    @BeforeEach
    void setUp() {
        // Create test roles
        userRole = AppRole.builder()
                .name("USER")
                .description("Test user role")
                .build();
        roleRepository.save(userRole);

        adminRole = AppRole.builder()
                .name("ADMIN")
                .description("Test admin role")
                .build();
        roleRepository.save(adminRole);

        // Create test user
        testUser = User.builder()
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .fullName("Test User")
                .educationLevel(EducationLevel.UNDERGRADUATE)
                .role(userRole) // Initially assign USER role
                .build();
        testUser = userRepository.save(testUser);
    }

    @Test
    void testUserHasOnlyOneRole() {
        // Verify user initially has one role
        List<RoleResponse> roles = adminUserRoleService.listUserRoles(testUser.getId());
        assertEquals(1, roles.size());
        assertEquals("USER", roles.get(0).name());
    }

    @Test
    void testGrantRoleReplacesExistingRole() {
        // Initially user has USER role
        List<RoleResponse> initialRoles = adminUserRoleService.listUserRoles(testUser.getId());
        assertEquals(1, initialRoles.size());
        assertEquals("USER", initialRoles.get(0).name());

        // Grant ADMIN role - should replace USER role
        List<RoleResponse> updatedRoles = adminUserRoleService.grantRole(testUser.getId(), adminRole.getId());
        
        // Verify user now has only ADMIN role
        assertEquals(1, updatedRoles.size());
        assertEquals("ADMIN", updatedRoles.get(0).name());

        // Verify the change persisted in database
        User savedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertNotNull(savedUser.getRole());
        assertEquals("ADMIN", savedUser.getRole().getName());
    }

    @Test
    void testRevokeRoleAssignsDefaultUserRole() {
        // Initially user has USER role
        List<RoleResponse> initialRoles = adminUserRoleService.listUserRoles(testUser.getId());
        assertEquals(1, initialRoles.size());
        assertEquals("USER", initialRoles.get(0).name());

        // Revoke USER role - should assign default USER role
        List<RoleResponse> updatedRoles = adminUserRoleService.revokeRole(testUser.getId(), userRole.getId());
        
        // Verify user now has USER role (default role)
        assertEquals(1, updatedRoles.size());
        assertEquals("USER", updatedRoles.get(0).name());

        // Verify the change persisted in database
        User savedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertNotNull(savedUser.getRole());
        assertEquals("USER", savedUser.getRole().getName());
    }

    @Test
    void testRevokeNonExistentRoleDoesNothing() {
        // Create another role that user doesn't have
        AppRole otherRole = AppRole.builder()
                .name("OTHER")
                .description("Other role")
                .build();
        roleRepository.save(otherRole);

        // Initially user has USER role
        List<RoleResponse> initialRoles = adminUserRoleService.listUserRoles(testUser.getId());
        assertEquals(1, initialRoles.size());

        // Try to revoke OTHER role (user doesn't have this role)
        List<RoleResponse> updatedRoles = adminUserRoleService.revokeRole(testUser.getId(), otherRole.getId());
        
        // Verify user still has USER role
        assertEquals(1, updatedRoles.size());
        assertEquals("USER", updatedRoles.get(0).name());
    }

    @Test
    void testGrantSameRoleTwice() {
        // Initially user has USER role
        List<RoleResponse> initialRoles = adminUserRoleService.listUserRoles(testUser.getId());
        assertEquals(1, initialRoles.size());
        assertEquals("USER", initialRoles.get(0).name());

        // Grant USER role again (should still have only one USER role)
        List<RoleResponse> updatedRoles = adminUserRoleService.grantRole(testUser.getId(), userRole.getId());
        
        // Verify user still has only one USER role
        assertEquals(1, updatedRoles.size());
        assertEquals("USER", updatedRoles.get(0).name());
    }

    @Test
    void testRevokeAdminRoleAssignsDefaultUserRole() {
        // First grant ADMIN role to user
        List<RoleResponse> adminRoles = adminUserRoleService.grantRole(testUser.getId(), adminRole.getId());
        assertEquals(1, adminRoles.size());
        assertEquals("ADMIN", adminRoles.get(0).name());

        // Now revoke ADMIN role - should assign default USER role
        List<RoleResponse> updatedRoles = adminUserRoleService.revokeRole(testUser.getId(), adminRole.getId());
        
        // Verify user now has USER role (default role)
        assertEquals(1, updatedRoles.size());
        assertEquals("USER", updatedRoles.get(0).name());

        // Verify the change persisted in database
        User savedUser = userRepository.findById(testUser.getId()).orElseThrow();
        assertNotNull(savedUser.getRole());
        assertEquals("USER", savedUser.getRole().getName());
    }

    @Test
    void testUserWithoutRole() {
        // Create user without any role
        User userWithoutRole = User.builder()
                .email("norole@example.com")
                .passwordHash("hashedPassword")
                .fullName("No Role User")
                .educationLevel(EducationLevel.UNDERGRADUATE)
                .role(null)
                .build();
        userWithoutRole = userRepository.save(userWithoutRole);

        // Verify user has no roles
        List<RoleResponse> roles = adminUserRoleService.listUserRoles(userWithoutRole.getId());
        assertEquals(0, roles.size());

        // Grant a role
        List<RoleResponse> updatedRoles = adminUserRoleService.grantRole(userWithoutRole.getId(), userRole.getId());
        assertEquals(1, updatedRoles.size());
        assertEquals("USER", updatedRoles.get(0).name());
    }
}
