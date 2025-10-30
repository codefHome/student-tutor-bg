package st.tutor.student_tutor.user.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import st.tutor.student_tutor.role.AppRole;
import st.tutor.student_tutor.role.repository.AppRoleRepository;
import st.tutor.student_tutor.user.EducationLevel;
import st.tutor.student_tutor.user.User;
import st.tutor.student_tutor.user.repository.UserRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@AutoConfigureWebMvc
class AdminUserRoleControllerTest {

    @Autowired
    private AdminUserRoleController controller;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppRoleRepository roleRepository;

    private MockMvc mockMvc;

    private User testUser;
    private AppRole userRole;
    private AppRole adminRole;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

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
    void testListUserRoles() throws Exception {
        mockMvc.perform(get("/api/admin/users/{userId}/roles", testUser.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("USER"));
    }

    @Test
    void testGrantRoleReplacesExistingRole() throws Exception {
        // Initially user has USER role
        mockMvc.perform(get("/api/admin/users/{userId}/roles", testUser.getId()))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("USER"));

        // Grant ADMIN role
        mockMvc.perform(post("/api/admin/users/{userId}/roles/{roleId}", testUser.getId(), adminRole.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("ADMIN"));

        // Verify the change persisted
        mockMvc.perform(get("/api/admin/users/{userId}/roles", testUser.getId()))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("ADMIN"));
    }

    @Test
    void testRevokeRoleAssignsDefaultUserRole() throws Exception {
        // Initially user has USER role
        mockMvc.perform(get("/api/admin/users/{userId}/roles", testUser.getId()))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("USER"));

        // Revoke USER role - should assign default USER role
        mockMvc.perform(delete("/api/admin/users/{userId}/roles/{roleId}", testUser.getId(), userRole.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("USER"));

        // Verify the change persisted
        mockMvc.perform(get("/api/admin/users/{userId}/roles", testUser.getId()))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("USER"));
    }

    @Test
    void testRevokeAdminRoleAssignsDefaultUserRole() throws Exception {
        // First grant ADMIN role
        mockMvc.perform(post("/api/admin/users/{userId}/roles/{roleId}", testUser.getId(), adminRole.getId()))
                .andExpect(jsonPath("$.data[0].name").value("ADMIN"));

        // Now revoke ADMIN role - should assign default USER role
        mockMvc.perform(delete("/api/admin/users/{userId}/roles/{roleId}", testUser.getId(), adminRole.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("USER"));

        // Verify the change persisted
        mockMvc.perform(get("/api/admin/users/{userId}/roles", testUser.getId()))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].name").value("USER"));
    }

    @Test
    void testUserNotFound() throws Exception {
        String nonExistentUserId = "00000000-0000-0000-0000-000000000000";
        
        mockMvc.perform(get("/api/admin/users/{userId}/roles", nonExistentUserId))
                .andExpect(status().isNotFound());
    }

    @Test
    void testRoleNotFound() throws Exception {
        String nonExistentRoleId = "00000000-0000-0000-0000-000000000000";
        
        mockMvc.perform(post("/api/admin/users/{userId}/roles/{roleId}", testUser.getId(), nonExistentRoleId))
                .andExpect(status().isNotFound());
    }
}
