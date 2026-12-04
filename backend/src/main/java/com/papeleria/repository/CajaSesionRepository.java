package com.papeleria.repository;

import com.papeleria.entity.CajaSesion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CajaSesionRepository extends JpaRepository<CajaSesion, Integer> {

    List<CajaSesion> findByEstado(String estado);
}
