package st.tutor.student_tutor.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;
        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getReason() != null ? ex.getReason() : ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> {
                    String field = err.getField();
                    String message = err.getDefaultMessage();
                    
                    // Make field names more user-friendly
                    switch (field) {
                        case "email":
                            return "Please provide a valid email address";
                        case "password":
                            return "Password is required and must meet security requirements";
                        case "fullName":
                            return "Please provide your full name";
                        case "educationLevel":
                            return "Please select your education level";
                        case "subjectsOfInterest":
                            return "Please select at least one subject of interest";
                        default:
                            return message != null ? message : "This field is invalid";
                    }
                })
                .collect(Collectors.joining(". "));
        HttpStatus status = HttpStatus.BAD_REQUEST;
        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                details.isEmpty() ? "Please check your input and try again" : details,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                "We're experiencing technical difficulties. Please try again later or contact support if the problem persists.",
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }
}
