package com.papeleria.repository;

import com.papeleria.entity.DetalleCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Integer> {

    List<DetalleCompra> findByCompraIdCompra(Integer idCompra);

    Optional<DetalleCompra> findTopByProductoIdProductoOrderByCompraFechaCompraDesc(Integer idProducto);
}
