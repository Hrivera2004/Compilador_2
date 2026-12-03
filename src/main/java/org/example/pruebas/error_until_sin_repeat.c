/*
 * Error sintactico: 'until' sin su 'repeat'.
 * ESPERADO: Error sintáctico en línea 8, columna 5: token inesperado 'until'
 */
int main(void)
{
    int i;
    until (i == 3);
    return 0;
}
