package com.papeleria.repository;

import com.papeleria.entity.IncidenciaProveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidenciaProveedorRepository extends JpaRepository<IncidenciaProveedor, Integer> {
    List<IncidenciaProveedor> findByProveedorIdProveedor(Integer idProveedor);
}
