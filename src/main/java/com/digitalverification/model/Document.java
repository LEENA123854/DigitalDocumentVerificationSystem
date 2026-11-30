
package com.digitalverification.model;

import java.sql.Date;
import java.sql.Timestamp;

public class Document {

    private String docId;
    private int docTypeId;
    private String holderName;
    private Integer holderId;
    private Date issueDate;
    private int issuerId;
    private String fileHash;
    private String qrCodePath;
    private String filePath;
    private String status;
    private Timestamp createdAt;

    // Optional field for join queries
    private String docTypeName;

    // Default Constructor
    public Document() {
    }

    // Full Parameterized Constructor
    public Document(String docId, int docTypeId, String holderName,
                    Integer holderId, Date issueDate, int issuerId,
                    String fileHash, String qrCodePath, String status,
                    Timestamp createdAt) {
        this.docId = docId;
        this.docTypeId = docTypeId;
        this.holderName = holderName;
        this.holderId = holderId;
        this.issueDate = issueDate;
        this.issuerId = issuerId;
        this.fileHash = fileHash;
        this.qrCodePath = qrCodePath;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Constructor for registration/insertion
    public Document(String docId, int docTypeId, String holderName,
                    Integer holderId, Date issueDate, int issuerId,
                    String fileHash, String qrCodePath, String status) {
        this.docId = docId;
        this.docTypeId = docTypeId;
        this.holderName = holderName;
        this.holderId = holderId;
        this.issueDate = issueDate;
        this.issuerId = issuerId;
        this.fileHash = fileHash;
        this.qrCodePath = qrCodePath;
        this.status = status;
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public int getDocTypeId() {
        return docTypeId;
    }

    public void setDocTypeId(int docTypeId) {
        this.docTypeId = docTypeId;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public Integer getHolderId() {
        return holderId;
    }

    public void setHolderId(Integer holderId) {
        this.holderId = holderId;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(Date issueDate) {
        this.issueDate = issueDate;
    }

    public int getIssuerId() {
        return issuerId;
    }

    public void setIssuerId(int issuerId) {
        this.issuerId = issuerId;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    public String getQrCodePath() {
        return qrCodePath;
    }

    public void setQrCodePath(String qrCodePath) {
        this.qrCodePath = qrCodePath;
    }

    // Original uploaded file path
    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getDocTypeName() {
        return docTypeName;
    }

    public void setDocTypeName(String docTypeName) {
        this.docTypeName = docTypeName;
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(this.status);
    }

    public boolean isRevoked() {
        return "REVOKED".equalsIgnoreCase(this.status);
    }

    @Override
    public String toString() {
        return "Document{" +
                "docId='" + docId + '\'' +
                ", docTypeId=" + docTypeId +
                ", holderName='" + holderName + '\'' +
                ", holderId=" + holderId +
                ", issueDate=" + issueDate +
                ", issuerId=" + issuerId +
                ", fileHash='" + fileHash + '\'' +
                ", filePath='" + filePath + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
