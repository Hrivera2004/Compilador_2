/*
 * Programa de prueba #2 (manual de Micro-C)
 *
 * Corrección respecto al manual: el original dice  i = scanf( "%d", &i );
 * pero en Micro-C scanf recibe un solo argumento y devuelve el valor leído,
 * y el operador & no existe en la gramática. Se usa  i = scanf( "%d" );
 *
 * ENTRADA: 10
 * SALIDA:  55
 */
int count( int n );
int
main( void )
{
    int i, sum;
    i = scanf( "%d" );       /* lea i */
    sum = count(i);          /* llame a count */
    printf( "%d\n", sum );   /* imprima resultados */
}
int
count( int n )
{
    int i, sum;
    i = 1;
    sum = 0;
    while ( i <= n ) {
        sum = sum + i;
        i = i + 1;
    }
    return sum;
}
