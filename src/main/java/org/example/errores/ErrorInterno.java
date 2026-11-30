package org.example.errores;

/**
 * Error del propio compilador, no del programa del usuario.
 */
public class ErrorInterno extends RuntimeException {
    public ErrorInterno(String mensaje) {
        super(mensaje);
    }
}
