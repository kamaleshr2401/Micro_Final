// repository/WardRepository.java

package com.urbanissue.tracker.repository;
 
import com.urbanissue.tracker.entity.Ward;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
 
public interface WardRepository extends JpaRepository<Ward, Long> {

    Optional<Ward> findByName(String name);

}
 