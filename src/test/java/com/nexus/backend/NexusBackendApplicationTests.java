package com.nexus.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class NexusBackendApplicationTests {

    @Test
    void contextLoads() {
        // Verifica que el contexto de Spring (seguridad, JPA, Swagger) arranca sin errores.
    }
}
