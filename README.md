# Compilador Micro-C

Compilador del lenguaje Micro-C (Compiladores II, UNITEC). Lee un programa escrito en Micro-C, hace el análisis léxico, sintáctico y semántico, y genera **LLVM IR** (`.ll`) que se puede ejecutar con `lli`. Incluye un IDE en Swing para cargar, compilar y ejecutar.

| Fase | Estado |
|---|---|
| Léxico y sintáctico (ANTLR 4) | Listo |
| Semántico (tabla de símbolos, tipos, ámbitos) | Listo |
| Generación de LLVM IR | Listo |
| Ejecución desde el IDE (`lli` + runtime en C) | Listo |
| Optimización: Constant Folding | Listo (se muestra en la pestaña **IR optimizado**) |
| Adición del manual: `repeat-until` | Listo |

## Requisitos

- **JDK 21**
- **Maven 3.9+** (o el que trae IntelliJ)
- **LLVM** con `clang` y `lli` en el `PATH`. Solo hace falta para el botón **Ejecutar**; compilar a `.ll` funciona sin LLVM.
  Para comprobarlo: `clang --version` y `lli --version`.

## Compilar y correr

```bash
mvn compile
```

Esto genera el lexer, el parser y los visitors a partir de `src/main/antlr4/org/example/parser/MicroC.g4` (quedan en `target/generated-sources/antlr4`) y compila el proyecto.

Para abrir el IDE:

- **IntelliJ:** ejecutar `org.example.Main`.
- **Terminal:** `mvn compile exec:java -Dexec.mainClass=org.example.Main`
  (en PowerShell: `mvn compile exec:java "-Dexec.mainClass=org.example.Main"`).

Conviene correrlo desde la raíz del proyecto: el botón Ejecutar busca `runtime/runtime.c` en el directorio de trabajo y en la carpeta del archivo cargado, subiendo por sus carpetas superiores.

## Uso del IDE

1. **Cargar:** abre un archivo `.c`, `.mc` o `.txt` en la pestaña **Fuente**, que también se puede editar.
2. **Compilar:** corre todas las fases sobre el texto del editor. Si todo sale bien:
    - guarda `<nombre>.ll` junto al archivo fuente y lo muestra en la pestaña **IR**;
    - muestra en **IR optimizado** la versión con Constant Folding y cuántas operaciones se calcularon en compilación.

   Si hay un error, la **Consola** muestra el primero (línea, columna y descripción) y el editor resalta esa línea.
3. **Ejecutar:** traduce `runtime/runtime.c` a `runtime/runtime.ll` con `clang` (solo la primera vez o si `runtime.c` cambió) y luego corre
   `lli --extra-module=runtime/runtime.ll <nombre>.ll`.
   La salida aparece en la **Consola**. Lo que pida `scanf` se escribe en el campo **Entrada** y se envía con Enter.

El botón Compilar no guarda los cambios del editor en el archivo fuente.

Mensajes de error en la consola:

- `Error léxico / sintáctico / semántico en línea L, columna C: ...` es un error en el programa Micro-C.
- `Error interno del compilador: ...` es un bug del compilador. La traza completa sale en la consola de Java.
- `No se pudo guardar el .ll: ...` es un problema al escribir el archivo (permisos, ruta).

## Correr un `.ll` sin el IDE

```bash
clang -S -emit-llvm runtime/runtime.c -o runtime/runtime.ll   # una sola vez
opt -passes=verify programa.ll -disable-output                # opcional: valida el IR
lli --extra-module=runtime/runtime.ll programa.ll             # ejecuta
```

Otra opción es generar un ejecutable: `clang programa.ll runtime/runtime.c -o programa`.

## El lenguaje

- **Tipos:** `int` (16 bits) y `char`. Las funciones también pueden ser `void`.
- **Statements:** expresión, `return`, `if` / `if-else`, `while`, `repeat-until`, bloque `{ }`, `break` y `continue`.
- **Operadores:** `+ - * /`, signo unario `+ -`, `== != < <= > >=` y asignación `=`.
- **Constantes:** enteros decimales y hexadecimales (`0xFB`), caracteres (`'a'`) y cadenas con `\n`, `\"` y `\\`.
- **Declaraciones:** variables globales y locales (las locales van al inicio de la función, sin inicializador), prototipos y funciones recursivas. Un prototipo admite `char *` y `...`.
- **Entrada y salida:** `scanf("%d")` y `scanf("%c")` **devuelven** el valor leído. `printf` recibe un formato y, como máximo, un valor (`%d` o `%c`; `%%` imprime `%`).
- **Comentarios:** `/* ... */`, sin anidar.

```c
repeat {
    i = i + 1;
} until (i > 3);
```

`repeat S until (c);` ejecuta `S` al menos una vez y **termina cuando `c` es verdadera**. `repeat` y `until` son palabras reservadas.

## Chequeos del compilador

El compilador se detiene en el primer error.

**Léxicos y sintácticos**
1. Caracteres o secuencias no reconocidas y errores de sintaxis.
2. Identificadores de máximo 12 caracteres.
3. Enteros dentro de 16 bits (`-32768` a `32767`; en hexadecimal hasta `0xFFFF`).

**Semánticos**
1. Ningún identificador se declara dos veces en el mismo ámbito.
2. Todo identificador se declara antes de usarse.
3. Debe existir una función `main`, definida y sin parámetros.
4. `+ - * /` y el signo unario solo aceptan `int`.
5. Las comparaciones requieren dos operandos del mismo tipo (`int` o `char`) y devuelven `int`.
6. En una asignación, la izquierda es una variable y ambos lados tienen el mismo tipo (`int` y `char` no se mezclan).
7. Las condiciones de `if`, `while` y `until` son `int` o `char`.
8. Las llamadas respetan el número y tipo de los argumentos.
9. Prototipo y definición tienen la misma firma; una función no se define dos veces.
10. `return` coincide con el tipo de la función; una función `void` no devuelve valor.
11. Toda función `int` o `char` (excepto `main`) retorna en todas sus rutas.
12. `break` y `continue` solo dentro de `while` o `repeat`.
13. Formato y argumentos de `printf` y `scanf`; estas funciones no se pueden redefinir.

Para el chequeo 11 se acepta: `return`; `if/else` donde ambas ramas retornan; `while` con constante distinta de 0 y sin `break`; y `repeat` sin `break` que sea `until (0)` o cuyo cuerpo siempre retorne (sin `continue`).

## Traducción a LLVM

- `int` → `i16`, `char` → `i8`, cadenas → `ptr` a una constante global.
- `main` devuelve `i32`; si no tiene `return`, devuelve 0.
- Variables globales: `@nombre = global i16 0`. Locales: `alloca` y `store` de 0.
- Las comparaciones producen `i1` y se extienden cuando se usan como valor.
- `printf` y `scanf` llaman al runtime: `microc_printf_text`, `microc_printf_i16`, `microc_printf_i8`, `microc_scan_i16` y `microc_scan_i8`.
- `while`: bloques `while_cond` → `while_body` → `while_fin`.
- `repeat`: bloques `repeat_body` → `repeat_cond` → `repeat_fin`. `break` salta a `repeat_fin` y `continue` a `repeat_cond`.
- El código posterior a un `return`, `break` o `continue` queda en un bloque `muerto<N>`, para que el IR siga siendo válido.

## Optimización: Constant Folding

Las operaciones entre constantes se calculan al compilar: aritmética, comparaciones, condiciones y conversiones de tipo. El resultado respeta el desborde de 16 bits. No se pliegan `x / 0` ni `-32768 / -1`.

Para `x = 4 * 8 + 2;`:

```llvm
; sin optimizar
%t0 = mul i16 4, 8
%t1 = add i16 %t0, 2
store i16 %t1, ptr %x.addr

; con Constant Folding
store i16 34, ptr %x.addr
```

El `.ll` que se guarda y se ejecuta es el **sin optimizar**; la versión optimizada solo se muestra en el IDE.

## Pruebas

Los programas del manual están en `src/main/java/org/example/pruebas/`.

| Archivo | Entrada | Salida esperada |
|---|---|---|
| `1_Calculo_de_una_expresion_simple.c` | `5` | `Resultado es 49` |
| `2_Llamada_simple_a_función.c` | `10` | `55` (ver nota) |
| `3_Calculo_recursivo_del_factorial.c` | `5` | `Factorial de 5 es 120` |

**Nota sobre el programa 2:** el manual trae `i = scanf( "%d", &i );`, que no es válido en Micro-C. Hay que cambiarlo por `i = scanf( "%d" );`.

Como `int` es de 16 bits, el factorial se desborda a partir de `8`.

## Estructura

```
src/main/antlr4/org/example/parser/MicroC.g4   gramática en notación ANTLR
src/main/java/org/example/
  Main.java        punto de entrada (abre el IDE)
  frontend.java    IDE: Cargar / Compilar / Ejecutar y pestañas
  Semantico/       CheckLexer (largo y rango) y Semantico (chequeos semánticos)
  TablaSymbolos/   tabla de símbolos con ámbitos
  Generacion/      GeneradorIR (visitor que emite LLVM IR y pliega constantes) y Valor
  enums/           Tipo y ClaseSimbolo
  errores/         errores léxicos, sintácticos, semánticos e internos
  pruebas/         programas del manual
runtime/runtime.c  printf y scanf de Micro-C implementados en C
```

## Limitaciones conocidas

- Un prototipo que nunca se define compila, pero el programa no se puede ejecutar si lo llama.
- Constant Folding no propaga valores de variables ni elimina las ramas que nunca se ejecutan.
- En las cadenas, las tildes y la `ñ` se escriben como un solo byte (Latin-1), así que la consola del IDE (UTF-8) no las muestra bien.