package com.poc.rag.domain.repository;

import com.poc.rag.domain.model.SanitizedData;

/**
 * Puerto de salida: abstracción para persistencia
 */
public interface DataSanitizedRepository {
    void save(SanitizedData data);
}