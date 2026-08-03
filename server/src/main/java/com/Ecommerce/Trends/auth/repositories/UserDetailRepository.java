package com.Ecommerce.Trends.auth.repositories;

import com.Ecommerce.Trends.auth.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for User entity database operations.
 */
@Repository
public interface UserDetailRepository extends JpaRepository<User, Long> {

    User findByEmail(String emailAddress);
}
