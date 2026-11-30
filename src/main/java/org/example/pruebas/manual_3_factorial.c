/*
 * Cálculo recursivo del factorial (manual de Micro-C)
 *
 * ENTRADA: 5
 * SALIDA:  Ingrese un entero: Factorial de 5 es 120
 *
 * Nota: int es de 16 bits, así que el mayor factorial correcto es 7! = 5040.
 */
int factorial( int n )
{
    if ( n <= 1 )
        return 1;
    else
        return n * factorial( n - 1 );
}
int main( void )
{
    int n, fact;
    printf( "Ingrese un entero: " );
    n = scanf( "%d" );          /* lea i */
    fact = factorial( n );      /* llame a factorial */
    printf( "Factorial de %d ", n );
    printf( "es %d\n", fact );
}
