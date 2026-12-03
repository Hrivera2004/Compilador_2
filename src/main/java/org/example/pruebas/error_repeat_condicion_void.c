/*
 * Error semantico: la condicion de until es de tipo Void.
 * ESPERADO: Error semántico en línea 12, columna 29: la condición debe ser
 *           de tipo Entero o Caracter, pero recibió Void
 */
void avisar(void)
{
    return;
}
int main(void)
{
    repeat avisar(); until (avisar());
    return 0;
}
