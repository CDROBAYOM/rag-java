package com.poc.rag.domain.model;

public class SanitizedData {
    private final String id;
    private final String content;
    
    public SanitizedData(String id, String content) {
        this.id = id;
        this.content = content;
    }
    
    public String getId() { return id; }
    public String getContent() { return content; }
}