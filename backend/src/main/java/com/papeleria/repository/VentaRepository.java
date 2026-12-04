package com.papeleria.repository;

import com.papeleria.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Integer> {

    List<Venta> findByCajaSesionIdSesion(Integer idSesion);
}
