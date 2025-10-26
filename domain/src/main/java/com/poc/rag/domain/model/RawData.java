package com.poc.rag.domain.model;

public class RawData {
    private final String content;
    
    public RawData(String content) {
        this.content = content;
    }
    
    public String getContent() { return content; }
}