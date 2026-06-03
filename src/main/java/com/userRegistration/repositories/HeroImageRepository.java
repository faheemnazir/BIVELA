package com.userRegistration.repositories;

import com.userRegistration.models.HeroImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HeroImageRepository extends JpaRepository<HeroImage, Long> {
}
