package com.papeleria.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bitacora")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bitacora {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bitacora")
    private Integer idBitacora;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empleado")
    private Empleado empleado;

    @Column(name = "email_empleado", length = 100)
    private String emailEmpleado;

    @Column(name = "accion", nullable = false, length = 100)
    private String accion;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "metodo", length = 10)
    private String metodo;

    @Column(name = "ruta", length = 255)
    private String ruta;

    @Column(name = "estado")
    private Integer estado;

    @Column(name = "ip", length = 45)
    private String ip;

    @Column(name = "exito", nullable = false)
    private Boolean exito;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @PrePersist
    void prePersist() {
        if (fechaHora == null) {
            fechaHora = LocalDateTime.now();
        }
        if (exito == null) {
            exito = true;
        }
    }
}
