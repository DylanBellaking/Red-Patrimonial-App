package cl.duoc.redpatrimonial.exception;

/** Regla de negocio violada (409/400). */
public class BusinessException extends RuntimeException {
    public BusinessException(String mensaje) { super(mensaje); }
}
