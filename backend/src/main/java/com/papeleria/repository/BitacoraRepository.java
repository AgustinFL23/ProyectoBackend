package com.papeleria.repository;

import com.papeleria.entity.Bitacora;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BitacoraRepository extends JpaRepository<Bitacora, Integer> {

    Page<Bitacora> findByEmailEmpleadoContainingIgnoreCase(String email, Pageable pageable);

    Page<Bitacora> findByAccionContainingIgnoreCase(String accion, Pageable pageable);

    Page<Bitacora> findByEmailEmpleadoContainingIgnoreCaseAndAccionContainingIgnoreCase(
            String email, String accion, Pageable pageable);
}
