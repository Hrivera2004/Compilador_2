/*
 * Error semantico: el break puede salir del repeat sin pasar por el
 * return, asi que f no retorna en todas sus rutas.
 * ESPERADO: Error semántico en línea 6, columna 5: la función 'f' no retorna un valor en todas sus rutas
 */
int f(int x)
{
    repeat {
        if (x > 0)
            break;
        return 1;
    } until (1);
}

int main(void)
{
    printf("%d\n", f(0));
    return 0;
}
