package com.digitalverification.model;

public class DocumentType {

    private int typeId;
    private String typeName;
    private String description;
    private boolean active;

    // Default Constructor
    public DocumentType() {
    }

    // Full Parameterized Constructor
    public DocumentType(int typeId, String typeName, String description, boolean active) {
        this.typeId = typeId;
        this.typeName = typeName;
        this.description = description;
        this.active = active;
    }

    // Constructor without typeId (useful when inserting new document types)
    public DocumentType(String typeName, String description, boolean active) {
        this.typeName = typeName;
        this.description = description;
        this.active = active;
    }

    // Getters and Setters
    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "DocumentType{" +
                "typeId=" + typeId +
                ", typeName='" + typeName + '\'' +
                ", description='" + description + '\'' +
                ", active=" + active +
                '}';
    }
}