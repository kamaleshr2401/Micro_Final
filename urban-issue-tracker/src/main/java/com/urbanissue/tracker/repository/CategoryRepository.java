// repository/CategoryRepository.java

package com.urbanissue.tracker.repository;
 
import com.urbanissue.tracker.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;
 
public interface CategoryRepository extends JpaRepository<Category, Long> {}
 