/*
 * while anidados con break y continue.
 * break y continue solo afectan al while más interno que los contiene.
 *
 * SALIDA:
 * i=1: 1 2 4
 * i=3: 1 2 4
 * fin i=4
 */
int main(void)
{
    int i, j;

    i = 0;
    while (i < 10) {
        i = i + 1;
        if (i == 2)
            continue;           /* externo: se salta i = 2 */
        if (i == 4)
            break;              /* externo: termina en i = 4 */

        printf("i=%d:", i);
        j = 0;
        while (j < 10) {
            j = j + 1;
            if (j == 3)
                continue;       /* interno: se salta j = 3 */
            if (j == 5)
                break;          /* interno: sale solo del while de j */
            printf(" %d", j);
        }
        printf("\n");
    }
    printf("fin i=%d\n", i);
    return 0;
}
