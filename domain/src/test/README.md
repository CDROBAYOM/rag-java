# Tests Unitarios para DataSanitizationService

## Descripción General

Este conjunto de tests unitarios valida el funcionamiento completo del servicio `DataSanitizationService`, que se encarga de sanitizar datos sensibles como IPs, documentos de identificación y emails antes de almacenarlos.

## Estructura de Tests

### 1. DataSanitizationServiceTest
**Ubicación**: `domain/src/test/java/com/poc/rag/domain/service/DataSanitizationServiceTest.java`

**Propósito**: Tests básicos de funcionalidad principal

**Tests incluidos**:
- ✅ Sanitización de IPs correctamente
- ✅ Sanitización de documentos de identificación
- ✅ Sanitización de emails
- ✅ Sanitización de múltiples tipos de datos sensibles
- ✅ Preservación de contenido sin datos sensibles
- ✅ Generación de IDs únicos
- ✅ Manejo de contenido vacío
- ✅ Manejo de contenido nulo
- ✅ Sanitización de diferentes formatos de IP
- ✅ Sanitización de diferentes formatos de email
- ✅ Persistencia usando el repositorio

### 2. DataSanitizationServiceEdgeCasesTest
**Ubicación**: `domain/src/test/java/com/poc/rag/domain/service/DataSanitizationServiceEdgeCasesTest.java`

**Propósito**: Tests para casos límite y validaciones específicas

**Tests incluidos**:
- ✅ Manejo de números que no son documentos (menos de 10 dígitos)
- ✅ Sanitización de documentos de exactamente 10 dígitos
- ✅ Sanitización de documentos de exactamente 13 dígitos
- ✅ Manejo de IPs inválidas que no coinciden con el patrón
- ✅ Manejo de emails malformados
- ✅ Manejo de contenido con caracteres especiales
- ✅ Manejo de contenido muy largo
- ✅ Sanitización en diferentes posiciones del texto
- ✅ Validación de formato UUID para IDs
- ✅ Verificación de llamadas exactas al repositorio

### 3. DataSanitizationServiceIntegrationTest
**Ubicación**: `domain/src/test/java/com/poc/rag/domain/integration/DataSanitizationServiceIntegrationTest.java`

**Propósito**: Tests de integración para validar el comportamiento completo

**Tests incluidos**:
- ✅ Procesamiento de flujo completo con datos reales (JSON)
- ✅ Procesamiento de múltiples operaciones secuenciales
- ✅ Mantenimiento de integridad de datos no sensibles
- ✅ Manejo de errores del repositorio
- ✅ Procesamiento de datos con formato JSON válido
- ✅ Validación de rendimiento con datos grandes

## Patrones de Sanitización Validados

### IPs
- **Patrón**: `\b(\d{1,3}\.){3}\d{1,3}\b`
- **Reemplazo**: `[REDACTED_IP]`
- **Ejemplos válidos**: `192.168.1.1`, `10.0.0.1`, `255.255.255.255`

### Documentos de Identificación
- **Patrón**: `\b\d{10,13}\b`
- **Reemplazo**: `[REDACTED_DOC]`
- **Ejemplos válidos**: `1234567890`, `1234567890123`

### Emails
- **Patrón**: `[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}`
- **Reemplazo**: `[REDACTED_EMAIL]`
- **Ejemplos válidos**: `user@example.com`, `admin@company.org`

## Cobertura de Tests

### Funcionalidades Validadas
- ✅ Sanitización de datos sensibles
- ✅ Generación de IDs únicos (UUID)
- ✅ Persistencia de datos sanitizados
- ✅ Manejo de casos límite (null, vacío, muy largo)
- ✅ Manejo de errores del repositorio
- ✅ Rendimiento con datos grandes
- ✅ Integridad de datos no sensibles

### Casos Edge Cubiertos
- ✅ Contenido nulo
- ✅ Contenido vacío
- ✅ Contenido muy largo (1000+ elementos)
- ✅ Caracteres especiales y acentos
- ✅ Datos malformados
- ✅ Múltiples tipos de datos sensibles en un solo texto
- ✅ Datos sensibles en diferentes posiciones del texto

## Ejecución de Tests

### Compilar Tests
```bash
mvn test-compile
```

### Ejecutar Todos los Tests
```bash
mvn test
```

### Ejecutar Tests Específicos
```bash
# Solo tests unitarios básicos
mvn test -Dtest=DataSanitizationServiceTest

# Solo tests de casos edge
mvn test -Dtest=DataSanitizationServiceEdgeCasesTest

# Solo tests de integración
mvn test -Dtest=DataSanitizationServiceIntegrationTest
```

## Resultados Esperados

Al ejecutar todos los tests, deberías ver:
```
Tests run: 27, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Tecnologías Utilizadas

- **JUnit 5**: Framework de testing
- **Mockito**: Para mocking del repositorio
- **Maven Surefire**: Para ejecución de tests
- **Spring Boot Test**: Para configuración de testing

## Notas Importantes

1. **Manejo de Null**: El servicio maneja correctamente contenido nulo sin lanzar excepciones
2. **Patrones Regex**: Los patrones están optimizados para detectar datos sensibles comunes
3. **IDs Únicos**: Cada operación genera un UUID único para identificación
4. **Mocking**: Se utiliza Mockito para aislar el servicio del repositorio
5. **Rendimiento**: Los tests validan que el procesamiento sea eficiente incluso con datos grandes

## Extensibilidad

Los tests están diseñados para ser fácilmente extensibles:
- Agregar nuevos patrones de sanitización
- Validar nuevos tipos de datos sensibles
- Probar diferentes estrategias de persistencia
- Validar configuraciones específicas del dominio
