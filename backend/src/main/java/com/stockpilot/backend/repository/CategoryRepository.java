package com.stockpilot.backend.repository;

import com.stockpilot.backend.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category,Long> {


    boolean existsByNameIgnoreCase(String name);

}
