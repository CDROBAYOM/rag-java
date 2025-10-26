package com.poc.rag.domain.integration;

import com.poc.rag.domain.model.RawData;
import com.poc.rag.domain.model.SanitizedData;
import com.poc.rag.domain.repository.DataSanitizedRepository;
import com.poc.rag.domain.service.DataSanitizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests de integración para DataSanitizationService
 * Valida el comportamiento completo del flujo de sanitización
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DataSanitizationService Integration Tests")
class DataSanitizationServiceIntegrationTest {

    @Mock
    private DataSanitizedRepository dataSanitizedRepository;

    private DataSanitizationService dataSanitizationService;
    private List<SanitizedData> savedData;

    @BeforeEach
    void setUp() {
        dataSanitizationService = new DataSanitizationService(dataSanitizedRepository);
        savedData = new ArrayList<>();
        
        // Configurar el mock para capturar los datos guardados
        doAnswer(invocation -> {
            SanitizedData data = invocation.getArgument(0);
            savedData.add(data);
            return null;
        }).when(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería procesar un flujo completo de sanitización con datos reales")
    void shouldProcessCompleteSanitizationFlowWithRealData() {
        // Given - datos que simulan un log real de aplicación
        String realLogData = "{\n" +
            "    \"timestamp\": \"2024-01-15T10:30:00Z\",\n" +
            "    \"user\": {\n" +
            "        \"email\": \"john.doe@company.com\",\n" +
            "        \"document\": \"1234567890123\",\n" +
            "        \"ip\": \"192.168.1.100\"\n" +
            "    },\n" +
            "    \"action\": \"login\",\n" +
            "    \"details\": \"Usuario john.doe@company.com con documento 1234567890123 se conectó desde 192.168.1.100\"\n" +
            "}";
        RawData rawData = new RawData(realLogData);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        
        // Verificar que todos los datos sensibles fueron sanitizados
        String sanitizedContent = result.getContent();
        assertTrue(sanitizedContent.contains("[REDACTED_EMAIL]"));
        assertTrue(sanitizedContent.contains("[REDACTED_DOC]"));
        assertTrue(sanitizedContent.contains("[REDACTED_IP]"));
        
        // Verificar que los datos originales fueron removidos
        assertFalse(sanitizedContent.contains("john.doe@company.com"));
        assertFalse(sanitizedContent.contains("1234567890123"));
        assertFalse(sanitizedContent.contains("192.168.1.100"));
        
        // Verificar que se guardó en el repositorio
        assertEquals(1, savedData.size());
        assertEquals(result, savedData.get(0));
    }

    @Test
    @DisplayName("Debería procesar múltiples operaciones de sanitización secuencialmente")
    void shouldProcessMultipleSanitizationOperationsSequentially() {
        // Given
        List<RawData> rawDataList = List.of(
            new RawData("Usuario admin@test.com conectado"),
            new RawData("Documento 9876543210 procesado"),
            new RawData("IP 10.0.0.1 registrada"),
            new RawData("Sin datos sensibles")
        );

        // When
        List<SanitizedData> results = new ArrayList<>();
        for (RawData rawData : rawDataList) {
            SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);
            results.add(result);
        }

        // Then
        assertEquals(4, results.size());
        assertEquals(4, savedData.size());
        
        // Verificar que cada resultado tiene un ID único
        List<String> ids = results.stream().map(SanitizedData::getId).toList();
        assertEquals(4, ids.stream().distinct().count());
        
        // Verificar contenido sanitizado
        assertEquals("Usuario [REDACTED_EMAIL] conectado", results.get(0).getContent());
        assertEquals("Documento [REDACTED_DOC] procesado", results.get(1).getContent());
        assertEquals("IP [REDACTED_IP] registrada", results.get(2).getContent());
        assertEquals("Sin datos sensibles", results.get(3).getContent());
    }

    @Test
    @DisplayName("Debería mantener la integridad de datos no sensibles")
    void shouldMaintainIntegrityOfNonSensitiveData() {
        // Given - datos con estructura compleja
        String complexData = "{\n" +
            "    \"transactionId\": \"TXN-12345\",\n" +
            "    \"amount\": 1500.50,\n" +
            "    \"currency\": \"USD\",\n" +
            "    \"customer\": {\n" +
            "        \"email\": \"customer@bank.com\",\n" +
            "        \"phone\": \"+1-555-123-4567\",\n" +
            "        \"address\": \"123 Main St, City, State 12345\"\n" +
            "    },\n" +
            "    \"merchant\": {\n" +
            "        \"name\": \"Test Store\",\n" +
            "        \"ip\": \"203.0.113.1\"\n" +
            "    }\n" +
            "}";
        RawData rawData = new RawData(complexData);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        String sanitizedContent = result.getContent();
        
        // Verificar que datos sensibles fueron sanitizados
        assertTrue(sanitizedContent.contains("[REDACTED_EMAIL]"));
        assertTrue(sanitizedContent.contains("[REDACTED_IP]"));
        
        // Verificar que datos no sensibles se mantuvieron
        assertTrue(sanitizedContent.contains("TXN-12345"));
        assertTrue(sanitizedContent.contains("1500.50"));
        assertTrue(sanitizedContent.contains("USD"));
        assertTrue(sanitizedContent.contains("+1-555-123-4567"));
        assertTrue(sanitizedContent.contains("123 Main St"));
        assertTrue(sanitizedContent.contains("Test Store"));
    }

    @Test
    @DisplayName("Debería manejar errores del repositorio correctamente")
    void shouldHandleRepositoryErrorsCorrectly() {
        // Given
        RawData rawData = new RawData("Test content");
        
        // Limpiar el mock anterior y configurar para lanzar una excepción
        reset(dataSanitizedRepository);
        doThrow(new RuntimeException("Database connection failed"))
            .when(dataSanitizedRepository).save(any(SanitizedData.class));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            dataSanitizationService.sanitizeAndStore(rawData);
        });
        
        // Verificar que se intentó guardar
        verify(dataSanitizedRepository, times(1)).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería procesar datos con formato JSON válido")
    void shouldProcessValidJsonFormatData() {
        // Given
        String jsonData = "{\n" +
            "    \"userId\": \"user123\",\n" +
            "    \"email\": \"test@example.com\",\n" +
            "    \"ipAddress\": \"192.168.0.1\",\n" +
            "    \"documentNumber\": \"1234567890123\",\n" +
            "    \"metadata\": {\n" +
            "        \"timestamp\": \"2024-01-15T10:30:00Z\",\n" +
            "        \"version\": \"1.0\"\n" +
            "    }\n" +
            "}";
        RawData rawData = new RawData(jsonData);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        String sanitizedContent = result.getContent();
        
        // Verificar sanitización
        assertTrue(sanitizedContent.contains("[REDACTED_EMAIL]"));
        assertTrue(sanitizedContent.contains("[REDACTED_IP]"));
        assertTrue(sanitizedContent.contains("[REDACTED_DOC]"));
        
        // Verificar que la estructura JSON se mantiene
        assertTrue(sanitizedContent.contains("\"userId\":"));
        assertTrue(sanitizedContent.contains("\"metadata\":"));
        assertTrue(sanitizedContent.contains("\"timestamp\":"));
        assertTrue(sanitizedContent.contains("\"version\":"));
    }

    @Test
    @DisplayName("Debería validar el rendimiento con datos grandes")
    void shouldValidatePerformanceWithLargeData() {
        // Given - generar datos grandes con múltiples elementos sensibles
        StringBuilder largeData = new StringBuilder();
        largeData.append("{\"logs\":[");
        
        for (int i = 0; i < 100; i++) {
            if (i > 0) largeData.append(",");
            largeData.append("{")
                   .append("\"id\":").append(i).append(",")
                   .append("\"email\":\"user").append(i).append("@example.com\",")
                   .append("\"ip\":\"192.168.1.").append(i % 255).append("\",")
                   .append("\"document\":\"").append(1000000000000L + i).append("\"")
                   .append("}");
        }
        largeData.append("]}");
        
        RawData rawData = new RawData(largeData.toString());

        // When
        long startTime = System.currentTimeMillis();
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);
        long endTime = System.currentTimeMillis();

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        
        // Verificar que el procesamiento fue rápido (menos de 1 segundo)
        assertTrue((endTime - startTime) < 1000, "El procesamiento debería ser rápido");
        
        // Verificar que se sanitizaron múltiples elementos
        String sanitizedContent = result.getContent();
        long emailCount = sanitizedContent.chars()
            .mapToObj(c -> (char) c)
            .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
            .toString()
            .split("\\[REDACTED_EMAIL\\]").length - 1;
        
        assertTrue(emailCount > 50, "Debería haber sanitizado múltiples emails");
        
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }
}
