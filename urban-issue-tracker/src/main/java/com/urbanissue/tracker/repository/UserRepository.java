// repository/UserRepository.java

package com.urbanissue.tracker.repository;
 
import com.urbanissue.tracker.entity.User;

import com.urbanissue.tracker.enums.Role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import java.util.Optional;
 
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByRoleAndWardId(Role role, Long wardId);

    List<User> findByRole(Role role);

}
 