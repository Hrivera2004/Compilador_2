/* ESPERA: línea 8, columna 9 (32768 no cabe en 16 bits sin el signo menos) */
int main(void)
{
    int x;

    x = -32768;     /* válido: límite inferior exacto */
    x = 32767;      /* válido: límite superior */
    x = 32768;      /* error */
}
