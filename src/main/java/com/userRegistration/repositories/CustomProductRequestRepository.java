package com.userRegistration.repositories;

import com.userRegistration.models.CustomProductRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomProductRequestRepository extends JpaRepository<CustomProductRequest, Long> {
    List<CustomProductRequest> findByUserId(Long userId);
}
