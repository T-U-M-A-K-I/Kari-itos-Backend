package backend.karinitos.controller;

import backend.karinitos.dto.descuentos.DescuentoDTO;
import backend.karinitos.dto.descuentos.DescuentoDTO.*;
import backend.karinitos.dto.imagenes.ImagenDTO;
import backend.karinitos.dto.productos.*;
import backend.karinitos.service.DescuentosService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class DescuentosController {

    private final DescuentosService servicio;

    // ==========================================
    // REGISTRAR DESCUENTO
    // ==========================================

    @PostMapping("/descuentos")
    @ResponseStatus(HttpStatus.CREATED)
    public DescuentoDTO registrar(
            @Valid @RequestBody Registro dto,
            Principal usuario) {

        return servicio.registrar(dto, usuario.getName());
    }

    // ==========================================
    // LISTAR DESCUENTOS
    // ==========================================

    @GetMapping("/descuentos")
    public PaginaDTO<DescuentoDTO> listar(
            @RequestParam(required = false) Long idProducto,
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamano) {

        return servicio.listar(idProducto, estado, pagina, tamano);
    }

    // ==========================================
    // OBTENER DESCUENTO
    // ==========================================

    @GetMapping("/descuentos/{id}")
    public DescuentoDTO obtener(@PathVariable Long id) {

        return servicio.obtener(id);
    }

    // ==========================================
    // DESACTIVAR DESCUENTO
    // ==========================================

    @PatchMapping("/descuentos/{id}/desactivar")
    public DescuentoDTO desactivar(
            @PathVariable Long id,
            Principal usuario) {

        return servicio.desactivar(id, usuario.getName());
    }

    // ==========================================
    // CONSULTAR PRECIOS
    // ==========================================

    @GetMapping("/descuentos/producto/{id}/precios")
    public List<Precio> precios(@PathVariable Long id) {

        return servicio.precios(id);
    }

    // ==========================================
    // OFERTAS PUBLICAS
    // ==========================================

    @GetMapping("/public/ofertas")
    public PaginaDTO<ImagenDTO.Tarjeta> ofertas(
            @Valid @ModelAttribute ConsultaProductosDTO consulta) {

        return servicio.ofertas(consulta);
    }

    // ==========================================
    // MANEJO DE ERRORES
    // ==========================================

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            ResponseStatusException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> invalido(Exception ex) {

        String msg = ex instanceof ResponseStatusException e
                ? e.getReason()
                : "Revisa el ID, JSON y fechas con zona horaria";

        return Map.of(
                "status", 400,
                "message", msg
        );
    }
}
