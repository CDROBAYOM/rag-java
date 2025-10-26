
package com.poc.rag.domain.model;

public class JsonFile {

    private String id;
    private String message;

    public JsonFile(String id, String message) {
        this.id = id;
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public String message(){
        return message;
    }

    public void setId(String id) {
        this.id = id;
    }
}