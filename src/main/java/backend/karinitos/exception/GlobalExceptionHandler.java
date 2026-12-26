
package backend.karinitos.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.OffsetDateTime;
import java.util.*;

import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<Map<String, Object>> respuesta(
            HttpStatus status, String mensaje) {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", OffsetDateTime.now());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", mensaje);

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(
            RecursoNoEncontradoException ex) {

        return respuesta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, Object>> negocio(
            ReglaNegocioException ex) {

        return respuesta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> credenciales() {

        return respuesta(
                HttpStatus.UNAUTHORIZED,
                "Usuario o contraseña incorrectos");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacion(
            MethodArgumentNotValidException ex) {

        String mensaje = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " +
                        error.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos");

        return respuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> integridad() {

        return respuesta(
                HttpStatus.CONFLICT,
                "La operación incumple una restricción de datos");
    }

    // ==========================================
    // ARCHIVO DEMASIADO GRANDE
    // ==========================================

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<?> archivoGrande() {

        return ResponseEntity.status(413).body(
                Map.of(
                        "status", 413,
                        "message", "Máximo 5 MB por imagen"));
    }

    // ==========================================
    // ARCHIVO NO ENVIADO
    // ==========================================

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<?> faltaArchivo(
            MissingServletRequestPartException ex) {

        return ResponseEntity.badRequest().body(
                Map.of(
                        "status", 400,
                        "message", "Falta el campo " + ex.getRequestPartName()));
    }
}
