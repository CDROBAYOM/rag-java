package com.poc.rag.domain.service;

import com.poc.rag.domain.model.RawData;
import com.poc.rag.domain.model.SanitizedData;
import com.poc.rag.domain.repository.DataSanitizedRepository;

import java.util.UUID;
import java.util.regex.Pattern;

public class DataSanitizationService {

    private final DataSanitizedRepository dataSanitizedRepository;

    // Patrones de sanitización (reglas de negocio)
    private static final Pattern IP_PATTERN = Pattern.compile("\\b(\\d{1,3}\\.){3}\\d{1,3}\\b");
    private static final Pattern DOC_PATTERN = Pattern.compile("\\b\\d{10,13}\\b");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");

    public DataSanitizationService(DataSanitizedRepository dataSanitizedRepository) {
        this.dataSanitizedRepository = dataSanitizedRepository;
    }

    /**
     * Sanitiza y persiste datos.
     * @param rawData Datos crudos a sanitizar
     * @return Datos sanitizados
     */
    public SanitizedData sanitizeAndStore(RawData rawData) {
        // 1. Aplicar reglas de sanitización
        String sanitizedContent = applySanitizationRules(rawData.getContent());
        
        // 2. Crear entidad de dominio
        SanitizedData sanitizedData = new SanitizedData(
            generateId(),
            sanitizedContent
        );
        
        // 3. Persistir usando la abstracción del repositorio
        dataSanitizedRepository.save(sanitizedData);
        
        return sanitizedData;
    }

    /**
     * Aplica todas las reglas de sanitización.
     */
    private String applySanitizationRules(String content) {
        if (content == null) {
            return null;
        }
        String sanitized = content;
        sanitized = IP_PATTERN.matcher(sanitized).replaceAll("[REDACTED_IP]");
        sanitized = DOC_PATTERN.matcher(sanitized).replaceAll("[REDACTED_DOC]");
        sanitized = EMAIL_PATTERN.matcher(sanitized).replaceAll("[REDACTED_EMAIL]");
        return sanitized;
    }

    private String generateId() {
        return UUID.randomUUID().toString();
    }
}