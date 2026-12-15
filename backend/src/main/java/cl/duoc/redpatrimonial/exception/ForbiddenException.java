package cl.duoc.redpatrimonial.exception;

/** El usuario está autenticado pero no puede operar sobre ese recurso. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String mensaje) { super(mensaje); }
}
