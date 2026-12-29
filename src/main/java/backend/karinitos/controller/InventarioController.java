package backend.karinitos.controller;

import backend.karinitos.dto.inventario.InventarioDTO;
import backend.karinitos.dto.inventario.InventarioDTO.*;
import backend.karinitos.dto.productos.PaginaDTO;
import backend.karinitos.service.InventarioService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService servicio;

    // 1. INVENTARIO GENERAL, STOCK BAJO Y AGOTADOS

    @GetMapping({
            "/inventario",
            "/inventario/{filtro:stock-bajo|agotados}"
    })
    public PaginaDTO<InventarioDTO> listar(
            @PathVariable(required = false) String filtro,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {

        return servicio.listar(
                filtro == null
                        ? null
                        : filtro.equals("agotados") ? "AGOTADO" : "BAJO",
                pagina,
                tamano);
    }

    // 2. STOCK POR PRESENTACIÓN

    @GetMapping("/inventario/{id:[0-9]+}")
    public InventarioDTO saldo(@PathVariable Long id) {

        return servicio.saldo(id);
    }

    // 3. STOCK POR PRODUCTO

    @GetMapping("/inventario/producto/{id}")
    public List<InventarioDTO> producto(@PathVariable Long id) {

        return servicio.producto(id);
    }

    // 4. ENTRADAS, SALIDAS Y AJUSTES

    @PostMapping("/inventario/{ruta:entrada|salida|ajuste}")
    @ResponseStatus(HttpStatus.CREATED)
    public Resultado registrar(
            @PathVariable String ruta,
            @Valid @RequestBody Operacion dto,
            Principal usuario) {

        return servicio.registrar(ruta, dto, usuario.getName());
    }

    // 5. HISTORIAL DE MOVIMIENTOS

    @GetMapping({
            "/movimientos-stock",
            "/movimientos-stock/presentacion/{id}",
            "/movimientos-stock/usuario/{autor}"
    })
    public PaginaDTO<Movimiento> historial(
            @PathVariable(required = false) Long id,
            @PathVariable(required = false) Long autor,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {

        return servicio.historial(id, autor, pagina, tamano);
    }

    // 6. REGISTRAR RESERVA

    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva reservar(
            @Valid @RequestBody Solicitud dto,
            Principal usuario) {

        return servicio.reservar(dto, usuario.getName());
    }

    // 7. LISTAR RESERVAS

    @GetMapping({
            "/reservas",
            "/reservas/{filtro:activas}"
    })
    public PaginaDTO<Reserva> reservas(
            @PathVariable(required = false) String filtro,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {

        return servicio.reservas(filtro != null, pagina, tamano);
    }

    // 8. BUSCAR RESERVA

    @GetMapping("/reservas/{id:[0-9]+}")
    public Reserva reserva(@PathVariable Long id) {

        return servicio.reserva(id);
    }

    // 9. ENTREGAR O CANCELAR RESERVA

    @PatchMapping("/reservas/{id}/{accion:entregar|cancelar}")
    public Reserva cerrar(
            @PathVariable Long id,
            @PathVariable String accion,
            Principal usuario) {

        return servicio.cerrar(id, accion.equals("entregar"), usuario.getName());
    }

    // MANEJO DE ERRORES

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> error(ResponseStatusException ex) {

        return ResponseEntity.status(ex.getStatusCode()).body(
                Map.of(
                        "status", ex.getStatusCode().value(),
                        "message", ex.getReason()));
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public Map<String, Object> invalido() {

        return Map.of(
                "status", 400,
                "message", "Revisa el ID, el JSON, el UUID y las fechas con zona horaria");
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(DuplicateKeyException.class)
    public Map<String, Object> duplicado() {

        return Map.of(
                "status", 409,
                "message", "Operación repetida. Consulta el historial antes de reintentar");
    }
}
