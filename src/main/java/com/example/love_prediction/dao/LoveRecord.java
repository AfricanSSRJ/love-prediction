package com.example.love_prediction.dao;

import javax.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="love_record")
public class LoveRecord {

    @Id
    @Column(name="id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name="person_a")
    private String personA;

    @Column(name="person_b")
    private String personB;

    @Column(name="created_at")
    private LocalDateTime createdAt;
    public LoveRecord() {
        this.createdAt = LocalDateTime.now();
    }

    public LoveRecord(String personA, String personB) {
        this.personA = personA;
        this.personB = personB;
        this.createdAt = LocalDateTime.now();
    }


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPersonA() {
        return personA;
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
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
