int g;
int main(void)
{
    int x;
    char c;
    x = 2 * 3 + 4;
    printf("%d\n", x);
    printf("%d\n", (10 - 4) / 3 * -2);
    printf("%d\n", 32767 + 1);
    printf("%d\n", 7 / 2);
    printf("%d\n", -7 / 2);
    printf("%d\n", 3 < 5);
    printf("%d\n", 2 == 3);
    c = 'a';
    printf("%c\n", c);
    g = x * (1 + 1);
    printf("%d\n", g);
    if (1 + 1 == 2) printf("si\n"); else printf("no\n");
    while (0) printf("nunca\n");
    printf("%d\n", 0xFF * 2);
    return 10 - 10;
}
