/*
 * Funciones que solo retornan dentro de un ciclo. El semantico debe
 * aceptar que retornan en todas sus rutas:
 *  - repeat cuyo cuerpo siempre retorna (corre al menos una vez)
 *  - repeat ... until (0) sin break (ciclo infinito)
 *  - while (1) sin break (ciclo infinito)
 * Un break dentro de un ciclo interno no cuenta para el externo.
 *
 * SALIDA:
 * 7
 * 16
 * 6
 * 3
 */
int siete(void)
{
    repeat {
        return 7;
    } until (1);
}

int potencia(int n)
{
    int p;
    p = 1;
    repeat {
        p = p * 2;
        if (p >= n)
            return p;
    } until (0);
}

int primerMult(int n)
{
    int i;
    i = 1;
    while (1) {
        if (i * n > 20)
            return i;
        i = i + 1;
    }
}

int cicloInterno(void)
{
    int k;
    k = 0;
    repeat {
        while (1) {
            k = k + 1;
            if (k == 3)
                break;          /* sale solo del while interno */
        }
        return k;
    } until (1);
}

int main(void)
{
    printf("%d\n", siete());
    printf("%d\n", potencia(10));
    printf("%d\n", primerMult(4));
    printf("%d\n", cicloInterno());
    return 0;
}
