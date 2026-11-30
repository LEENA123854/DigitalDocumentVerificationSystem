
package com.digitalverification.model;

import java.sql.Timestamp;

public class IdentityDocument {

    private long identityDocumentId;
    private int userId;
    private String identityType;
    private String storageKey;
    private String fileHash;
    private String maskedDocumentNumber;
    private String status;
    private boolean current;
    private Timestamp uploadedAt;
    private Timestamp reviewedAt;
    private Integer reviewedBy;

    // Default Constructor
    public IdentityDocument() {
    }

    // Full Parameterized Constructor
    public IdentityDocument(long identityDocumentId, int userId,
                            String identityType, String storageKey,
                            String fileHash, String maskedDocumentNumber,
                            String status, boolean current,
                            Timestamp uploadedAt, Timestamp reviewedAt,
                            Integer reviewedBy) {

        this.identityDocumentId = identityDocumentId;
        this.userId = userId;
        this.identityType = identityType;
        this.storageKey = storageKey;
        this.fileHash = fileHash;
        this.maskedDocumentNumber = maskedDocumentNumber;
        this.status = status;
        this.current = current;
        this.uploadedAt = uploadedAt;
        this.reviewedAt = reviewedAt;
        this.reviewedBy = reviewedBy;
    }

    // Constructor for new identity document upload
    public IdentityDocument(int userId, String identityType,
                            String storageKey, String fileHash,
                            String maskedDocumentNumber) {

        this.userId = userId;
        this.identityType = identityType;
        this.storageKey = storageKey;
        this.fileHash = fileHash;
        this.maskedDocumentNumber = maskedDocumentNumber;
        this.status = "PENDING";
        this.current = false;
    }

    public long getIdentityDocumentId() {
        return identityDocumentId;
    }

    public void setIdentityDocumentId(long identityDocumentId) {
        this.identityDocumentId = identityDocumentId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getIdentityType() {
        return identityType;
    }

    public void setIdentityType(String identityType) {
        this.identityType = identityType;
    }

    public String getStorageKey() {
        return storageKey;
    }

    public void setStorageKey(String storageKey) {
        this.storageKey = storageKey;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    public String getMaskedDocumentNumber() {
        return maskedDocumentNumber;
    }

    public void setMaskedDocumentNumber(String maskedDocumentNumber) {
        this.maskedDocumentNumber = maskedDocumentNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isCurrent() {
        return current;
    }

    public void setCurrent(boolean current) {
        this.current = current;
    }

    public Timestamp getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Timestamp uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public Timestamp getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(Timestamp reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public Integer getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Integer reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public boolean isVerified() {
        return "VERIFIED".equalsIgnoreCase(status);
    }

    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(status);
    }

    public boolean isRejected() {
        return "REJECTED".equalsIgnoreCase(status);
    }

    public boolean isReplaced() {
        return "REPLACED".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "IdentityDocument{" +
                "identityDocumentId=" + identityDocumentId +
                ", userId=" + userId +
                ", identityType='" + identityType + '\'' +
                ", status='" + status + '\'' +
                ", current=" + current +
                ", uploadedAt=" + uploadedAt +
                '}';
    }
}
