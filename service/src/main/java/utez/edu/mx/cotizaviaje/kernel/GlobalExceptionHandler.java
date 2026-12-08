package utez.edu.mx.cotizaviaje.kernel;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ApiResponse> error(String message, HttpStatus status) {
        return new ResponseEntity<>(new ApiResponse(message, null, true, status), status);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> badBody(HttpMessageNotReadableException ex) {
        return error("Datos inválidos en la petición", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse> badParam(MethodArgumentTypeMismatchException ex) {
        return error("Parámetro inválido: " + ex.getName(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> general(Exception ex) {
        return error("Error interno del servidor", HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
