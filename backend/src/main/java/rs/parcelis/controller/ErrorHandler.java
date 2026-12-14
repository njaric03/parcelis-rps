package rs.parcelis.controller;

import java.util.stream.Collectors;

import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Pravi poruke na srpskom za greške koje baca sam Spring.
 * ResponseStatusException iz servisa već nosi svoju poruku, pa ovde nije potrebna.
 *
 * <p>Spring ima i svoj obrađivač sa porukama na engleskom, pa @Order stavlja ovaj ispred njega.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ErrorHandler {
    @ExceptionHandler
    public ProblemDetail handleInvalidInput(MethodArgumentNotValidException exception) {
        String messages = exception.getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining(" "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, messages);
    }

    /** Dva korisnika su istovremeno menjala isti red (@Version). */
    @ExceptionHandler
    public ProblemDetail handleSimultaneousChange(ObjectOptimisticLockingFailureException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "Neko drugi je upravo izmenio iste podatke. Osvežite stranu.");
    }
}
