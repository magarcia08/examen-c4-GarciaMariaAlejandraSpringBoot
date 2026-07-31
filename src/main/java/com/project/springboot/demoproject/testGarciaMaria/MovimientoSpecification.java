package com.project.springboot.demoproject.testGarciaMaria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.project.springboot.demoproject.entities.Movimiento;
import com.project.springboot.demoproject.entities.MovimientoDetalle;
import com.project.springboot.demoproject.enums.TipoMovimiento;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;


public final class MovimientoSpecification {

    private MovimientoSpecification() {
    }

    public static Specification<Movimiento> conFiltros(Long bodegaId, Long productoId, TipoMovimiento tipo,
            LocalDateTime fechaInicio, LocalDateTime fechaFin) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (bodegaId != null) {
                predicates.add(cb.or(
                        cb.equal(root.get("bodegaOrigen").get("id"), bodegaId),
                        cb.equal(root.get("bodegaDestino").get("id"), bodegaId)));
            }

            if (productoId != null) {
                Join<Movimiento, MovimientoDetalle> detalles = root.join("detalles");
                predicates.add(cb.equal(detalles.get("producto").get("id"), productoId));
                query.distinct(true); // evita filas repetidas si el join trae varias coincidencias
            }

            if (tipo != null) {
                predicates.add(cb.equal(root.get("tipo"), tipo));
            }

            if (fechaInicio != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("fecha"), fechaInicio));
            }

            if (fechaFin != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("fecha"), fechaFin));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}