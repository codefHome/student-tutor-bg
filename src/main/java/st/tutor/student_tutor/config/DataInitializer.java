package st.tutor.student_tutor.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import st.tutor.student_tutor.role.AppRole;
import st.tutor.student_tutor.role.repository.AppRoleRepository;
import st.tutor.student_tutor.user.EducationLevel;
import st.tutor.student_tutor.user.User;
import st.tutor.student_tutor.user.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AppRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                          AppRoleRepository roleRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== DataInitializer: Starting data initialization ===");

        // Create default roles if they don't exist
        if (roleRepository.findByNameIgnoreCase("ADMIN").isEmpty()) {
            AppRole adminRole = AppRole.builder()
                    .name("ADMIN")
                    .description("Administrator role")
                    .build();
            roleRepository.save(adminRole);
            System.out.println("Created ADMIN role");
        } else {
            System.out.println("ADMIN role already exists");
        }

        if (roleRepository.findByNameIgnoreCase("USER").isEmpty()) {
            AppRole userRole = AppRole.builder()
                    .name("USER")
                    .description("Default user role")
                    .build();
            roleRepository.save(userRole);
            System.out.println("Created USER role");
        } else {
            System.out.println("USER role already exists");
        }

        // Create default admin user if it doesn't exist
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            AppRole adminRole = roleRepository.findByNameIgnoreCase("ADMIN").orElseThrow();

            User adminUser = User.builder()
                    .email("admin@example.com")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .fullName("Admin User")
                    .educationLevel(EducationLevel.UNDERGRADUATE)
                    .role(adminRole)
                    .build();

            userRepository.save(adminUser);
            System.out.println("Created admin user: admin@example.com");
        } else {
            System.out.println("Admin user already exists");
        }

        // Check existing users and ensure they have roles
        System.out.println("Checking existing users for role assignment...");
        var allUsers = userRepository.findAll();
        for (User user : allUsers) {
            if (user.getRole() == null) {
                System.out.println("User " + user.getEmail() + " has no role, assigning default USER role");
                AppRole userRole = roleRepository.findByNameIgnoreCase("USER")
                        .orElseGet(() -> roleRepository.save(AppRole.builder()
                                .name("USER")
                                .description("Default user role")
                                .build()));
                user.setRole(userRole);
                userRepository.save(user);
            }
        }

        System.out.println("=== DataInitializer: Data initialization completed ===");
    }
}
