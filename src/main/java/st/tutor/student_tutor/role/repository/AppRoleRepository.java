package st.tutor.student_tutor.role.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import st.tutor.student_tutor.role.AppRole;

import java.util.Optional;
import java.util.UUID;

public interface AppRoleRepository extends JpaRepository<AppRole, UUID> {
    Optional<AppRole> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
