package com.project.springboot.demoproject.testGarciaMaria;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.springboot.demoproject.dto.AuditoriaResponse;
import com.project.springboot.demoproject.dto.MovimientoResponse;
import com.project.springboot.demoproject.dto.reportes.ProductoMasMovidoDto;
import com.project.springboot.demoproject.dto.reportes.ReporteResumenDto;
import com.project.springboot.demoproject.dto.reportes.StockPorBodegaDto;
import com.project.springboot.demoproject.enums.TipoMovimiento;
import com.project.springboot.demoproject.repositories.AuditoriaRepository;
import com.project.springboot.demoproject.repositories.BodegaRepository;
import com.project.springboot.demoproject.repositories.InventarioBodegaRepository;
import com.project.springboot.demoproject.repositories.MovimientoDetalleRepository;
import com.project.springboot.demoproject.repositories.MovimientoRepository;
import com.project.springboot.demoproject.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService {

    private final InventarioBodegaRepository inventarioBodegaRepository;
    private final MovimientoDetalleRepository movimientoDetalleRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;
    private final AuditoriaRepository auditoriaRepository;

    public List<StockPorBodegaDto> stockTotalPorBodega() {
        return inventarioBodegaRepository.obtenerStockTotalPorBodega().stream()
                .map(fila -> new StockPorBodegaDto((Long) fila[0], (String) fila[1], ((Number) fila[2]).longValue()))
                .toList();
    }

    public List<ProductoMasMovidoDto> productosMasMovidos() {
        return movimientoDetalleRepository.obtenerProductosMasMovidos().stream()
                .map(fila -> new ProductoMasMovidoDto((Long) fila[0], (String) fila[1], ((Number) fila[2]).longValue()))
                .toList();
    }

    public List<ProductoMasMovidoDto> productosMasMovidosPorFecha(LocalDateTime inicio, LocalDateTime fin) {
        return movimientoDetalleRepository.obtenerProductosMasMovidosPorFecha(inicio, fin).stream()
                .map(fila -> new ProductoMasMovidoDto((Long) fila[0], (String) fila[1], ((Number) fila[2]).longValue()))
                .toList();
    }

    public ReporteResumenDto resumenGeneral() {
        ReporteResumenDto resumen = new ReporteResumenDto();
        resumen.setStockPorBodega(stockTotalPorBodega());
        resumen.setProductosMasMovidos(productosMasMovidos());
        resumen.setTotalBodegas(bodegaRepository.count());
        resumen.setTotalProductos(productoRepository.count());
        resumen.setTotalMovimientos(movimientoRepository.count());
        return resumen;
    }


    public List<MovimientoResponse> reporteMovimientos(Long bodegaId, Long productoId, TipoMovimiento tipoMovimiento,
            LocalDateTime fechaInicio, LocalDateTime fechaFin) {

        return movimientoRepository
                .findAllById((Iterable<Long>) MovimientoSpecification.conFiltros(bodegaId, productoId, tipoMovimiento, fechaInicio, fechaFin))
                .stream()
                .map(MovimientoResponse::desde)
                .toList();
    }

   
    public List<AuditoriaResponse> reporteAuditoria(Long productoId, LocalDateTime fechaInicio, LocalDateTime fechaFin,
            String campoModificado) {

        return auditoriaRepository
                .findAllById((Iterable<Long>) AuditoriaSpecification.conFiltros(productoId, fechaInicio, fechaFin, campoModificado))
                .stream()
                .map(AuditoriaResponse::desde)
                .toList();
    }
}