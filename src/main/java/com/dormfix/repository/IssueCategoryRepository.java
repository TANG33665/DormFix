package com.dormfix.repository;

import com.dormfix.domain.IssueCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueCategoryRepository extends JpaRepository<IssueCategory, Long> {
    List<IssueCategory> findByActiveTrueOrderByNameAsc();
}