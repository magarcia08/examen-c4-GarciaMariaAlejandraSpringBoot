package com.project.springboot.demoproject.testGarciaMaria;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.springboot.demoproject.dto.BodegaResponse;
import com.project.springboot.demoproject.dto.MovimientoResponse;
import com.project.springboot.demoproject.dto.ProductoResponse;
import com.project.springboot.demoproject.dto.reportes.ProductoMasMovidoDto;
import com.project.springboot.demoproject.dto.reportes.ReporteResumenDto;
import com.project.springboot.demoproject.dto.reportes.StockPorBodegaDto;
import com.project.springboot.demoproject.enums.TipoMovimiento;
import com.project.springboot.demoproject.services.BodegaService;
import com.project.springboot.demoproject.services.MovimientoService;
import com.project.springboot.demoproject.services.ProductoService;
import com.project.springboot.demoproject.services.ReporteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Consultas avanzadas y reporte resumen general")
@SecurityRequirement(name = "bearerAuth")
public class ReporteController {

    private final ReporteService reporteService;
    private final MovimientoService movimientoService;
    private final ProductoService productoService;
    private final BodegaService bodegaService;


    @GetMapping("/stock-por-bodega")
    @Operation(summary = "Stock total por bodega")
    public List<StockPorBodegaDto> stockPorBodega() {
        return reporteService.stockTotalPorBodega();
    }

    @GetMapping
    @Operation(summary = "Listar movimientos (filtros opcionales: rango de fechas, tipo o usuario)")
    public List<MovimientoResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta,
            @RequestParam(required = false) TipoMovimiento tipo,
            @RequestParam(required = false) Long usuarioId) {

        if (desde != null && hasta != null) return movimientoService.buscarPorRangoFechas(desde, hasta);
        if (tipo != null) return movimientoService.buscarPorTipo(tipo);
        if (usuarioId != null) return movimientoService.buscarPorUsuario(usuarioId);
        return movimientoService.listarTodos();
    }

    @GetMapping
    @Operation(summary = "Listar productos (filtros opcionales por nombre o categoria)")
    public List<ProductoResponse> listar(@RequestParam(required = false) String nombre,
                                          @RequestParam(required = false) String categoria) {
        if (nombre != null) return productoService.buscarPorNombre(nombre);
        if (categoria != null) return productoService.buscarPorCategoria(categoria);
        return productoService.listarTodos();
    }

    @GetMapping
    @Operation(summary = "Listar todas las bodegas (opcionalmente filtrar por ubicacion)")
    public List<BodegaResponse> listar(@RequestParam(required = false) String ubicacion) {
        return ubicacion == null ? bodegaService.listarTodas() : bodegaService.buscarPorUbicacion(ubicacion);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una bodega por id")
    public BodegaResponse obtener(@PathVariable Long id) {
        return bodegaService.obtenerPorId(id);
    }


    @GetMapping("/productos-mas-movidos")
    @Operation(summary = "Productos mas movidos (opcionalmente en un rango de fechas)")
    public List<ProductoMasMovidoDto> productosMasMovidos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        if (desde != null && hasta != null) {
            return reporteService.productosMasMovidosPorFecha(desde, hasta);
        }
        return reporteService.productosMasMovidos();
    }

    @GetMapping("/resumen")
    @Operation(summary = "Resumen general del sistema: stock por bodega, productos mas movidos y totales")
    public ReporteResumenDto resumen() {
        return reporteService.resumenGeneral();
    }
}
