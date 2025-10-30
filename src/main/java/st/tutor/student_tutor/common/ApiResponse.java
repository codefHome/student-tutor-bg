package st.tutor.student_tutor.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXXX")
    private OffsetDateTime timestamp;
    private boolean success;
    private String message;
    private T data;
    private String path;

    public ApiResponse() {}

    public ApiResponse(boolean success, String message, T data, String path) {
        this.timestamp = OffsetDateTime.now();
        this.success = success;
        this.message = message;
        this.data = data;
        this.path = path;
    }

    // Static factory methods for common responses
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Operation completed successfully", data, null);
    }

    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null, null);
    }

    public static <T> ApiResponse<T> created(T data, String message) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<>(true, "Resource created successfully", data, null);
    }

    public static <T> ApiResponse<T> updated(T data, String message) {
        return new ApiResponse<>(true, message, data, null);
    }

    public static <T> ApiResponse<T> updated(T data) {
        return new ApiResponse<>(true, "Resource updated successfully", data, null);
    }

    public static <T> ApiResponse<T> deleted(String message) {
        return new ApiResponse<>(true, message, null, null);
    }

    public static <T> ApiResponse<T> deleted() {
        return new ApiResponse<>(true, "Resource deleted successfully", null, null);
    }

    // Getters and setters
    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public T getData() { return data; }
    public void setData(T data) { this.data = data; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
}

