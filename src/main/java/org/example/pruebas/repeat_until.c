/*
 * repeat-until: el cuerpo se ejecuta al menos una vez y el ciclo
 * termina cuando la condicion es VERDADERA (al reves que un do-while).
 * break sale del repeat; continue salta a la condicion.
 *
 * SALIDA:
 * 1 2 3 4 5
 * una vez: 100
 * 1 2 4 5
 * i=1: 1 2
 * i=2: 1 2
 */
int main(void)
{
    int i, j;

    /* ciclo normal: se repite hasta que i == 5 */
    i = 0;
    repeat {
        i = i + 1;
        printf("%d ", i);
    } until (i == 5);
    printf("\n");

    /* la condicion ya es verdadera, pero el cuerpo corre una vez */
    i = 100;
    repeat
        printf("una vez: %d\n", i);
    until (i > 0);

    /* continue va a la condicion; break sale del ciclo */
    i = 0;
    repeat {
        i = i + 1;
        if (i == 3)
            continue;           /* se salta el 3 */
        if (i == 6)
            break;              /* termina antes de llegar a 10 */
        printf("%d ", i);
    } until (i >= 10);
    printf("\n");

    /* repeat dentro de un while: el break solo sale del repeat */
    i = 0;
    while (i < 2) {
        i = i + 1;
        printf("i=%d:", i);
        j = 0;
        repeat {
            j = j + 1;
            if (j == 3)
                break;
            printf(" %d", j);
        } until (0);            /* nunca se cumple: solo sale con break */
        printf("\n");
    }
    return 0;
}