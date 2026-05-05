package com.userRegistration.repositories;

import com.userRegistration.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Find root categories (no parent)
    List<Category> findByParentIsNull();

    // Find subcategories of a category
    List<Category> findByParentId(Long parentId);
}