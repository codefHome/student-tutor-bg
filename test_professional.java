import st.tutor.student_tutor.user.EducationLevel;

public class TestProfessional {
    public static void main(String[] args) {
        // Test if PROFESSIONAL enum value can be created and serialized
        EducationLevel professional = EducationLevel.PROFESSIONAL;
        System.out.println("PROFESSIONAL enum value: " + professional);
        System.out.println("PROFESSIONAL name: " + professional.name());
        System.out.println("PROFESSIONAL toString: " + professional.toString());
        
        // Test JSON serialization
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            String json = mapper.writeValueAsString(professional);
            System.out.println("JSON: " + json);
            
            EducationLevel deserialized = mapper.readValue(json, EducationLevel.class);
            System.out.println("Deserialized: " + deserialized);
        } catch (Exception e) {
            System.out.println("JSON serialization error: " + e.getMessage());
        }
    }
}

