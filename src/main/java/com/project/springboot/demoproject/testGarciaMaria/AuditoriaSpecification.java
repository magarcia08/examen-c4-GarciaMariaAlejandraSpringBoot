package com.project.springboot.demoproject.testGarciaMaria;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.project.springboot.demoproject.entities.Auditoria;

import jakarta.persistence.criteria.Predicate;


public final class AuditoriaSpecification {

    private AuditoriaSpecification() {
    }

    public static Specification<Auditoria> conFiltros(Long productoId, LocalDateTime fechaInicio,
            LocalDateTime fechaFin, String campoModificado) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

           
            if (productoId != null) {
                predicates.add(cb.equal(root.get("entidadAfectada"), "producto"));
                predicates.add(cb.equal(root.get("entidadId"), productoId));
            }

            if (fechaInicio != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("fechaHora"), fechaInicio));
            }

            if (fechaFin != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("fechaHora"), fechaFin));
            }

            if (campoModificado != null && !campoModificado.isBlank()) {
                String patron = "%\"" + campoModificado.toLowerCase() + "\":%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("valoresAnteriores")), patron),
                        cb.like(cb.lower(root.get("valoresNuevos")), patron)));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}