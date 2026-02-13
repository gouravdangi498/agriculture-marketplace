package com.agri.repository;

import com.agri.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByPhone(String phone);
    
    Optional<User> findByEmailOrPhone(String email, String phone);
    
    boolean existsByEmail(String email);
    
    boolean existsByPhone(String phone);
    
    List<User> findByRole(User.Role role);
    
    List<User> findByRoleAndStatus(User.Role role, User.Status status);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = ?1")
    Long countByRole(User.Role role);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = ?1 AND u.status = ?2")
    Long countByRoleAndStatus(User.Role role, User.Status status);
}