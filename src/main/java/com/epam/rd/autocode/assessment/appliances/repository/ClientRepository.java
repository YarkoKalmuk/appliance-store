package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByEmail(String email);
    Optional<Client> findByCard(String card);

    @Query("SELECT c FROM Client c WHERE c.email = :email AND c.password = :password")
    Optional<Client> findByEmailAndPassword(@Param("email") String email, @Param("password") String password);
}
