package com.pb.account.presentation.exception;

import com.pb.account.application.exception.ClienteNoDisponibleException;
import com.pb.account.application.exception.CuentaInactivaException;
import com.pb.account.application.exception.CuentaNoExisteException;
import com.pb.account.application.exception.CuentaYaExisteException;
import com.pb.account.application.exception.MontoMovimientoInvalidoException;
import com.pb.account.application.exception.MovimientoNoExisteException;
import com.pb.account.application.exception.MovimientoYaCorregidoException;
import com.pb.account.application.exception.RangoFechasInvalidoException;
import com.pb.account.application.exception.SaldoInicialInvalidoException;
import com.pb.account.application.exception.SaldoNoDisponibleException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({CuentaNoExisteException.class, MovimientoNoExisteException.class})
    public ResponseEntity<ProblemDetail> handleNotFound(RuntimeException exception) {
        return createProblem(HttpStatus.NOT_FOUND, "Recurso no encontrado", exception.getMessage());
    }

    @ExceptionHandler({CuentaYaExisteException.class, CuentaInactivaException.class,
            SaldoNoDisponibleException.class,
            MovimientoYaCorregidoException.class, ClienteNoDisponibleException.class})
    public ResponseEntity<ProblemDetail> handleConflict(RuntimeException exception) {
        return createProblem(HttpStatus.CONFLICT, "Operacion no permitida", exception.getMessage());
    }

    @ExceptionHandler({SaldoInicialInvalidoException.class, MontoMovimientoInvalidoException.class,
            RangoFechasInvalidoException.class})
    public ResponseEntity<ProblemDetail> handleInvalidOperation(RuntimeException exception) {
        return createProblem(HttpStatus.BAD_REQUEST, "Solicitud invalida", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException exception) {
        String detail = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return createProblem(HttpStatus.BAD_REQUEST, "Solicitud invalida", detail);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ProblemDetail> handleUnreadableRequest(Exception exception) {
        return createProblem(HttpStatus.BAD_REQUEST, "Solicitud invalida", "Revisa los datos enviados");
    }

    private ResponseEntity<ProblemDetail> createProblem(HttpStatus status, String title, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        return ResponseEntity.status(status).body(problemDetail);
    }
}
