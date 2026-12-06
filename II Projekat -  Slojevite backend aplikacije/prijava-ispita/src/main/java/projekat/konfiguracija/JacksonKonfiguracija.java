package projekat.konfiguracija;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Provider;

@Provider
public class JacksonKonfiguracija
        implements ContextResolver<ObjectMapper> {

    private final ObjectMapper objectMapper;

    public JacksonKonfiguracija() {

        objectMapper = new ObjectMapper();

        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // Vraca konfigurisan Jackson ObjectMapper.
    @Override
    public ObjectMapper getContext(Class<?> tip) {
        return objectMapper;
    }
}