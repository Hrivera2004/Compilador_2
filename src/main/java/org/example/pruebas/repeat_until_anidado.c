/*
 * repeat-until: return dentro del cuerpo, repeat anidado, condicion
 * constante (until (1) ejecuta el cuerpo una sola vez), continue que
 * salta directo a la condicion y un repeat cuyo cuerpo es solo break.
 *
 * SALIDA:
 * 8
 * 10
 * 97 98 99 100 101
 * 3
 * fin
 */
int primero(int n)
{
    int i;
    i = 0;
    repeat {
        i = i + 1;
        if (i * i > n)
            return i;           /* sale de la funcion desde el cuerpo */
    } until (i > 100);
    return -1;
}

int sum(int n)
{
    int s;
    s = 0;
    repeat
        repeat {                /* until (1): el cuerpo corre una vez */
            s = s + n;
            n = n - 1;
        } until (1);
    until (n <= 0);
    return s;                   /* 4 + 3 + 2 + 1 */
}

int main(void)
{
    int c, k;
    printf("%d\n", primero(50));
    printf("%d\n", sum(4));
    c = 97;
    repeat { printf("%d ", c); c = c + 1; } until (c > 101);
    printf("\n");
    k = 0;
    repeat { k = k + 1; continue; } until (k == 3);
    printf("%d\n", k);
    repeat break; until (0);    /* el bloque de la condicion queda inalcanzable */
    printf("fin\n");
    return 0;
}
