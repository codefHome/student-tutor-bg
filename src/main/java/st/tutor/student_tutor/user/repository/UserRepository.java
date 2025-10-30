package st.tutor.student_tutor.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import st.tutor.student_tutor.user.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
