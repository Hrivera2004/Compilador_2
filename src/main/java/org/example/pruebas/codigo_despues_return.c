/*
 * Código después de un return (inalcanzable). Es válido en C, así que debe
 * compilar sin errores; el generador lo pone en un bloque "muerto" y el IR
 * debe pasar  opt -passes=verify.
 *
 * SALIDA:
 * 10
 * 3
 * listo
 */
int diez(void)
{
    return 10;
    printf("esto no se imprime\n");
    return 20;
}

int primerMayor(int n)
{
    int i;
    i = 1;
    while (i < 100) {
        if (i * n > 20) {
            return i;
            i = 0;              /* inalcanzable, dentro de un if y un while */
        }
        i = i + 1;
    }
    return -1;
}

void avisar(void)
{
    printf("listo\n");
    return;
    printf("tampoco esto\n");
}

int main(void)
{
    printf("%d\n", diez());
    printf("%d\n", primerMayor(7));
    avisar();
    return 0;
    printf("ni esto\n");
}
