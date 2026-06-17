package com.example.love_prediction.dto;

import java.time.LocalDateTime;

public class LoveRecordDTO {
    private long id;
    private String personA;
    private String personB;
    private LocalDateTime CreatedAt;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPersonA() {
        return personA;
    }

    public LoveRecordDTO() {
        this.CreatedAt = LocalDateTime.now();
    }

    public void setPersonA(String personA) {
        this.personA = personA;
    }

    public String getPersonB() {
        return personB;
    }

    public void setPersonB(String personB) {
        this.personB = personB;
    }

    public LocalDateTime getCreatedAt() {
        return CreatedAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        CreatedAt = createdAt;
    }
}
