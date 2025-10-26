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
 * Tests unitarios para DataSanitizationService
 * Valida el funcionamiento de la sanitización de datos sensibles
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DataSanitizationService Tests")
class DataSanitizationServiceTest {

    @Mock
    private DataSanitizedRepository dataSanitizedRepository;

    private DataSanitizationService dataSanitizationService;

    @BeforeEach
    void setUp() {
        dataSanitizationService = new DataSanitizationService(dataSanitizedRepository);
    }

    @Test
    @DisplayName("Debería sanitizar IPs correctamente")
    void shouldSanitizeIPsCorrectly() {
        // Given
        String contentWithIP = "Usuario conectado desde 192.168.1.100 y 10.0.0.1";
        RawData rawData = new RawData(contentWithIP);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Usuario conectado desde [REDACTED_IP] y [REDACTED_IP]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar documentos de identificación correctamente")
    void shouldSanitizeDocumentsCorrectly() {
        // Given
        String contentWithDoc = "Usuario con documento 1234567890 y 9876543210987";
        RawData rawData = new RawData(contentWithDoc);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Usuario con documento [REDACTED_DOC] y [REDACTED_DOC]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar emails correctamente")
    void shouldSanitizeEmailsCorrectly() {
        // Given
        String contentWithEmail = "Contactar a usuario@example.com o admin@company.org";
        RawData rawData = new RawData(contentWithEmail);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Contactar a [REDACTED_EMAIL] o [REDACTED_EMAIL]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar múltiples tipos de datos sensibles")
    void shouldSanitizeMultipleSensitiveDataTypes() {
        // Given
        String contentWithMultiple = "Usuario john@example.com con documento 1234567890 conectado desde 192.168.1.100";
        RawData rawData = new RawData(contentWithMultiple);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("Usuario [REDACTED_EMAIL] con documento [REDACTED_DOC] conectado desde [REDACTED_IP]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería mantener contenido sin datos sensibles intacto")
    void shouldKeepNonSensitiveContentIntact() {
        // Given
        String safeContent = "Este es un mensaje normal sin datos sensibles";
        RawData rawData = new RawData(safeContent);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(safeContent, result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería generar IDs únicos para cada sanitización")
    void shouldGenerateUniqueIdsForEachSanitization() {
        // Given
        RawData rawData1 = new RawData("Contenido 1");
        RawData rawData2 = new RawData("Contenido 2");

        // When
        SanitizedData result1 = dataSanitizationService.sanitizeAndStore(rawData1);
        SanitizedData result2 = dataSanitizationService.sanitizeAndStore(rawData2);

        // Then
        assertNotNull(result1.getId());
        assertNotNull(result2.getId());
        assertNotEquals(result1.getId(), result2.getId());
        verify(dataSanitizedRepository, times(2)).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería manejar contenido vacío correctamente")
    void shouldHandleEmptyContentCorrectly() {
        // Given
        RawData rawData = new RawData("");

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería manejar contenido nulo correctamente")
    void shouldHandleNullContentCorrectly() {
        // Given
        RawData rawData = new RawData(null);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertNotNull(result.getId());
        assertNull(result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar IPs con diferentes formatos")
    void shouldSanitizeDifferentIPFormats() {
        // Given
        String contentWithVariousIPs = "IPs: 1.1.1.1, 255.255.255.255, 0.0.0.0";
        RawData rawData = new RawData(contentWithVariousIPs);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertEquals("IPs: [REDACTED_IP], [REDACTED_IP], [REDACTED_IP]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería sanitizar emails con diferentes dominios")
    void shouldSanitizeDifferentEmailFormats() {
        // Given
        String contentWithVariousEmails = "Emails: test@domain.com, user.name@sub.domain.org, admin+tag@example.co.uk";
        RawData rawData = new RawData(contentWithVariousEmails);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        assertNotNull(result);
        assertEquals("Emails: [REDACTED_EMAIL], [REDACTED_EMAIL], [REDACTED_EMAIL]", result.getContent());
        verify(dataSanitizedRepository).save(any(SanitizedData.class));
    }

    @Test
    @DisplayName("Debería persistir datos sanitizados usando el repositorio")
    void shouldPersistSanitizedDataUsingRepository() {
        // Given
        String content = "Datos sensibles: user@test.com";
        RawData rawData = new RawData(content);

        // When
        SanitizedData result = dataSanitizationService.sanitizeAndStore(rawData);

        // Then
        verify(dataSanitizedRepository, times(1)).save(result);
        assertNotNull(result);
        assertEquals("Datos sensibles: [REDACTED_EMAIL]", result.getContent());
    }
}
