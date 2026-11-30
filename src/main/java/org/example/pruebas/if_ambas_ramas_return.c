/*
 * if/else donde las dos ramas retornan.
 * El semántico debe aceptar que signo() y mayor() retornan en todas las rutas,
 * y el IR no debe dejar ningún bloque sin terminador después del if.
 *
 * SALIDA:
 * -1 0 1
 * z
 */
int signo(int n)
{
    if (n < 0)
        return -1;
    else if (n == 0)
        return 0;
    else
        return 1;
}

char mayor(char a, char b)
{
    if (a > b) {
        return a;
    } else {
        return b;
    }
}

int main(void)
{
    printf("%d ", signo(-7));
    printf("%d ", signo(0));
    printf("%d\n", signo(32767));
    printf("%c\n", mayor('m', 'z'));
    return 0;
}
