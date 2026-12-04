package com.estacione.repository;

import com.estacione.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {


    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

}
