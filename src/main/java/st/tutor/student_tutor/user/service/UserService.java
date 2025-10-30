package st.tutor.student_tutor.user.service;

import st.tutor.student_tutor.user.dto.UserResponse;

import java.util.List;
import java.util.UUID;

public interface UserService {
    List<UserResponse> getAll();
    UserResponse getById(UUID id);
}
