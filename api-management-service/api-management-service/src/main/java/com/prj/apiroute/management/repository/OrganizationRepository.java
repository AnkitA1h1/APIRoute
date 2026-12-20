package com.prj.apiroute.management.repository;

import com.prj.apiroute.management.entity.Organization;
import com.prj.apiroute.management.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization,Long> {

    boolean existsByNameIgnoreCase(String name);
    boolean existsBySlugIgnoreCase(String slug);

    List<Organization> findAllByStatusNot(OrganizationStatus organizationStatus);

    Optional<Organization> findByIdAndStatusNot(Long id, OrganizationStatus organizationStatus);
}
