package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.ClientProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientProfileRepository extends JpaRepository<ClientProfile, Long> {

}
