package com.dormfix.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "issue_categories")
public class IssueCategory {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private boolean active;

    protected IssueCategory() {
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}