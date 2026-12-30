
package com.resumeanalyzer.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resumes")
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Resume belongs to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Original file name uploaded by user
    @Column(nullable = false)
    private String fileName;

    // Unique file name
    @Column(nullable = false, unique = true)
    private String storedFileName;

    // Existing file location (preserved for compatibility)
    @Column(nullable = false)
    private String filePath;

    // Actual PDF binary data stored in MySQL
    @Column(name = "file_data", columnDefinition = "MEDIUMBLOB")
    private byte[] fileData;

    // Date and time of upload
    private LocalDateTime uploadedAt;

    public Resume() {
    }

    public Resume(
            User user,
            String fileName,
            String storedFileName,
            String filePath) {

        this.user = user;
        this.fileName = fileName;
        this.storedFileName = storedFileName;
        this.filePath = filePath;
    }

    @PrePersist
    public void prePersist() {
        uploadedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStoredFileName() {
        return storedFileName;
    }

    public void setStoredFileName(String storedFileName) {
        this.storedFileName = storedFileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public byte[] getFileData() {
        return fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
