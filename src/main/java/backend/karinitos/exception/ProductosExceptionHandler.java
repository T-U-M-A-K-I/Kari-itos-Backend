package backend.karinitos.exception;

import backend.karinitos.controller.ProductosController;
import backend.karinitos.controller.ProductosPublicController;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

@RestControllerAdvice(
    assignableTypes = {
        ProductosController.class,
        ProductosPublicController.class
    }
)
public class ProductosExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
        ProductoInvalidoException.class,
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class
    })
    public Map<String, Object> datosInvalidos(Exception ex) {

        String mensaje = ex instanceof ProductoInvalidoException
                ? ex.getMessage()
                : "Verifica el ID y el formato del JSON";

        return Map.of(
                "status", 400,
                "error", "Bad Request",
                "message", mensaje
        );
    }
}