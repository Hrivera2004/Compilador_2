/*
 * printf con %c y con %%.
 *
 * SALIDA:
 * letra: A
 * 100%
 * avance: 75%
 * A%
 * %c literal y luego z
 */
int main(void)
{
    char c;
    int p;

    c = 'A';
    p = 75;
    printf("letra: %c\n", c);              /* %c con una variable char */
    printf("100%%\n");                     /* %% sin segundo argumento */
    printf("avance: %d%%\n", p);           /* %d seguido de %% */
    printf("%c%%\n", c);                   /* %c seguido de %% */
    printf("%%c literal y luego %c\n", 'z'); /* %%c no es una conversión */
    return 0;
}
