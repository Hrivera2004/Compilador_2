/*
 * Caso límite de 16 bits: -32768 es la constante más pequeña válida.
 * (32768 sin el signo menos no cabe: ver error_rango.c)
 *
 * SALIDA:
 * -32768
 * -32768
 * 32767
 * -32768
 * 1
 */
int main(void)
{
    int minimo, maximo, hex;

    minimo = -32768;
    hex = 0x8000;                   /* mismo patrón de bits que -32768 */
    maximo = 32767;

    printf("%d\n", minimo);
    printf("%d\n", hex);
    printf("%d\n", minimo - 1);     /* se desborda a 32767 (aritmética de 16 bits) */
    printf("%d\n", maximo + 1);     /* se desborda a -32768 */
    printf("%d\n", minimo == hex);  /* comparación impresa con %d */
    return 0;
}
