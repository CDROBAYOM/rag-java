package com.poc.rag.domain.service;

import com.poc.rag.domain.model.RawData;
import com.poc.rag.domain.model.SanitizedData;
import com.poc.rag.domain.repository.DataSanitizedRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests adicionales para casos edge y validaciones específicas de DataSanitizationService
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DataSanitizationService Edge Cases Tests")
class DataSanitizationServiceEdgeCasesTest {

    @Mock
    private DataSanitizedRepository dataSanitizedRepository;

    private DataSanitizationService dataSanitizationService;

    @BeforeEach
    void setUp() {
        dataSanitizationService = new DataSanitizationService(dataSanitizedRepository);
    }

    @Test
    @DisplayName("Debería manejar números que no son documentos de identificación")
    void shouldHandleNumbersThatAreNotDocuments() {
        // Given - números que no cumplen el patrón de documento (menos de 10 dígitos)
        String contentWithShortNumbers = "Teléfono: 123456789, Código: 12345";
        RawData rawData = new RawData(contentWithShortNumbers);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then - estos números NO deberían ser sanitizados
        assertNotNull(result);
        assertEquals("Teléfono: 123456789, Código: 12345", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar documentos de exactamente 10 dígitos")
    void shouldSanitizeDocumentsWithExactlyTenDigits() {
        // Given
        String contentWithTenDigitDoc = "Documento: 1234567890";
        RawData rawData = new RawData(contentWithTenDigitDoc);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertEquals("Documento: [REDACTED_DOC]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar documentos de exactamente 13 dígitos")
    void shouldSanitizeDocumentsWithExactlyThirteenDigits() {
        // Given
        String contentWithThirteenDigitDoc = "Documento: 1234567890123";
        RawData rawData = new RawData(contentWithThirteenDigitDoc);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertEquals("Documento: [REDACTED_DOC]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería manejar IPs inválidas que no coinciden con el patrón")
    void shouldHandleInvalidIPsThatDontMatchPattern() {
        // Given - IPs que no son válidas pero podrían confundirse
        String contentWithInvalidIPs = "IPs inválidas: 999.999.999.999, 192.168.1, 256.1.1.1";
        RawData rawData = new RawData(contentWithInvalidIPs);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then - solo las IPs válidas deberían ser sanitizadas
        assertNotNull(result);
        assertEquals("IPs inválidas: [REDACTED_IP], 192.168.1, [REDACTED_IP]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería manejar emails malformados")
    void shouldHandleMalformedEmails() {
        // Given - emails que no cumplen el patrón completo
        String contentWithMalformedEmails = "Emails: user@, @domain.com, user.domain.com, user@domain";
        RawData rawData = new RawData(contentWithMalformedEmails);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then - solo los emails válidos deberían ser sanitizados
        assertNotNull(result);
        assertEquals("Emails: user@, @domain.com, user.domain.com, user@domain", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería manejar contenido con caracteres especiales")
    void shouldHandleContentWithSpecialCharacters() {
        // Given
        String contentWithSpecialChars = "Contenido con ñ, á, é, í, ó, ú y símbolos: @#$%^&*()";
        RawData rawData = new RawData(contentWithSpecialChars);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertEquals("Contenido con ñ, á, é, í, ó, ú y símbolos: @#$%^&*()", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería manejar contenido muy largo")
    void shouldHandleVeryLongContent() {
        // Given
        StringBuilder longContent = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            longContent.append("Usuario").append(i).append("@example.com ");
        }
        RawData rawData = new RawData(longContent.toString());

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertTrue(result.getContent().contains("[REDACTED_EMAIL]"));
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar datos sensibles en diferentes posiciones del texto")
    void shouldSanitizeSensitiveDataInDifferentTextPositions() {
        // Given
        String contentWithSensitiveDataAtDifferentPositions = 
            "192.168.1.1 al inicio, " +
            "en medio user@test.com texto, " +
            "al final 1234567890123";
        RawData rawData = new RawData(contentWithSensitiveDataAtDifferentPositions);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertEquals(
            "[REDACTED_IP] al inicio, " +
            "en medio [REDACTED_EMAIL] texto, " +
            "al final [REDACTED_DOC]",
            result.getContent()
        );
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería generar IDs con formato UUID válido")
    void shouldGenerateValidUUIDFormatIds() {
        // Given
        RawData rawData = new RawData("Test content");

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        // Verificar que el ID tiene el formato de UUID (36 caracteres con guiones)
        assertTrue(result.getId().matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}"));
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería llamar al repositorio exactamente una vez por operación")
    void shouldCallRepositoryExactlyOncePerOperation() {
        // Given
        RawData rawData = new RawData("Test content");

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        verify(dataSanitizedRepository, times(1)).save(result);
        verifyNoMoreInteractions(dataSanitizedRepository);
    }
}
