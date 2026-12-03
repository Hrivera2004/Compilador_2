# Compilador Micro-C

Compilador del lenguaje Micro-C (Compiladores II, UNITEC). Lee un programa `.c`, hace el análisis léxico, sintáctico y semántico, y genera **LLVM IR** (`.ll`) que se puede ejecutar con `lli`. Incluye un IDE en Swing para cargar, compilar y ejecutar.

| Fase | Estado |
|---|---|
| Léxico y sintáctico (ANTLR 4) | Listo |
| Semántico (tabla de símbolos, tipos, ámbitos) | Listo |
| Generación de LLVM IR | Listo |
| Ejecución desde el IDE (`lli` + runtime en C) | Listo |
| Optimización | Pendiente (la pestaña "IR optimizado" todavía está vacía) |

## Requisitos

- **JDK 21**
- **Maven 3.9+** (o el Maven que trae IntelliJ)
- **LLVM** con `clang` y `lli` en el `PATH`. Solo hace falta para el botón **Ejecutar**; compilar a `.ll` funciona sin LLVM.
  Para comprobarlo: `clang --version` y `lli --version`. Si `lli` no aparece, tu instalación de LLVM no lo trae y el botón Ejecutar no va a funcionar.

## Compilar y correr

```bash
mvn compile
```

Esto genera el lexer, el parser y los visitors a partir de `src/main/antlr4/org/example/parser/MicroC.g4` (quedan en `target/generated-sources/antlr4`) y compila todo el proyecto.

Para abrir el IDE:

- **IntelliJ:** ejecutar `org.example.Main`.
- **Terminal:** `mvn compile exec:java -Dexec.mainClass=org.example.Main`
  (en PowerShell va entre comillas: `mvn compile exec:java "-Dexec.mainClass=org.example.Main"`).

Conviene correrlo desde la raíz del proyecto: el botón Ejecutar busca `runtime/runtime.c` en el directorio de trabajo y en las carpetas superiores al archivo cargado.

## Uso del IDE

1. **Cargar:** abre un archivo `.c`, `.mc` o `.txt`; se muestra en la pestaña **Fuente**, que también se puede editar.
2. **Compilar:** corre todas las fases. Si todo sale bien, guarda `<nombre>.ll` junto al archivo fuente y lo muestra en la pestaña **IR**.
   Si hay un error, la **Consola** muestra el primero (con línea, columna y descripción) y el editor resalta esa línea.
3. **Ejecutar:** la primera vez traduce `runtime/runtime.c` a `runtime/runtime.ll` con `clang`, y luego corre
   `lli --extra-module=runtime/runtime.ll <nombre>.ll`. La salida aparece en la **Consola**; lo que pida `scanf` se escribe en el campo **Entrada** y se envía con Enter.

En la consola hay tres tipos de mensaje de error:

- `Error léxico / sintáctico / semántico en línea L, columna C: ...` es un error en el programa Micro-C.
- `Error interno del compilador (no es un error en tu programa): ...` significa que el compilador llegó a un estado que el análisis debió impedir: es un bug del compilador. La traza completa se imprime en la consola de Java (stderr), por ejemplo en la ventana Run de IntelliJ.
- `No se pudo guardar el archivo .ll: ...` es un problema al escribir el archivo (permisos, ruta).

## Correr un `.ll` sin el IDE

```bash
clang -S -emit-llvm runtime/runtime.c -o runtime/runtime.ll   # una sola vez
opt -passes=verify programa.ll -disable-output                # opcional: valida el IR
lli --extra-module=runtime/runtime.ll programa.ll             # ejecuta
```

Otra opción es generar un ejecutable: `clang programa.ll runtime/runtime.c -o programa`.

## Estructura

```
src/main/antlr4/org/example/parser/MicroC.g4   gramática del manual, en notación ANTLR
src/main/java/org/example/
  Main.java                   punto de entrada (abre el IDE)
  frontend.java               IDE: Cargar / Compilar / Ejecutar y pestañas
  Semantico/CheckLexer.java   validaciones léxicas: largo de identificadores (12), rango de enteros (16 bits)
  Semantico/Semantico.java    declaraciones, ámbitos, tipos, llamadas, return, break/continue, printf/scanf
  TablaSymbolos/              tabla de símbolos con ámbitos anidados
  Generacion/GeneradorIR.java visitor que emite LLVM IR
  errores/                    ErrorCompilacion (léxico/sintáctico), ErrorSemantico, ErrorInterno
  pruebas/                    programas de prueba (ver abajo)
runtime/runtime.c             printf/scanf de Micro-C implementados en C
```

## Cómo se traduce Micro-C a LLVM

- `int` → `i16`, `char` → `i8`, strings → `ptr` a una constante global en UTF-8.
- `main` devuelve `i32` (lo que espera el sistema operativo); si no tiene `return`, devuelve 0.
- Variables globales: `@nombre = global i16 0`. Variables locales y parámetros: `alloca` en el bloque `entry`; las locales empiezan en 0.
- Las comparaciones producen `i1`; se extienden a `i16` cuando se usan como valor (por ejemplo, en `printf("%d", a < b)`).
- `printf` y `scanf` se llaman a través del runtime: `microc_printf_text`, `microc_printf_i16`, `microc_printf_i8`, `microc_scan_i16` y `microc_scan_i8`.
- `while (c) S`: bloques `while_cond` → `while_body` → `while_fin`; la condición se evalúa antes del cuerpo.
- `repeat S until (c);`: bloques `repeat_body` → `repeat_cond` → `repeat_fin`. El cuerpo corre al menos una vez y el ciclo **termina cuando la condición es verdadera** (al revés que `do-while`): `br i1 c, label %repeat_fin, label %repeat_body`. `break` va a `repeat_fin` y `continue` va a `repeat_cond`.
- `repeat` y `until` son palabras reservadas: no se pueden usar como nombres de variables o funciones.
- Para decidir si una función `int`/`char` retorna en todas sus rutas, el semántico acepta: `return`, `if/else` con ambas ramas que retornan, `while (constante ≠ 0)` sin `break`, y `repeat` sin `break` cuyo cuerpo siempre retorna (sin `continue`) o con `until (0)`.
- El código que queda después de un `return`, `break` o `continue` se coloca en un bloque `muerto<N>` sin predecesores, para que el IR siga siendo válido.

## Pruebas

Están en `src/main/java/org/example/pruebas/`. Cada archivo indica en el comentario inicial la entrada y la salida esperadas (o, en las pruebas de error, la línea donde debe fallar). Para correrlas: Cargar → Compilar → Ejecutar y comparar con el comentario.

| Archivo | Qué prueba | Entrada |
|---|---|---|
| `prueba_valida.c` | Programa grande sin E/S: recursión, while, if/else, hex, prototipos, función variádica. Solo compila: no se puede ejecutar porque `registrar` es un prototipo sin definición | — |
| `prueba_error.c` | Función `int` que no retorna en todas las rutas (error semántico, línea 3) | — |
| `manual_1_expresion.c` | Programa #1 del manual | `5` |
| `manual_2_count.c` | Programa #2 del manual, con `i = scanf("%d");` en lugar de `scanf("%d", &i)` | `10` |
| `manual_3_factorial.c` | Factorial recursivo del manual | `5` |
| `while_anidado.c` | `while` anidados; `break` y `continue` solo afectan al ciclo interno | — |
| `if_ambas_ramas_return.c` | `if/else` (y `else if`) donde todas las ramas retornan | — |
| `codigo_despues_return.c` | Código inalcanzable después de `return`, también en funciones `void` y dentro de un `while` | — |
| `repeat_until.c` | `repeat ... until`: el cuerpo corre al menos una vez, `break`/`continue`, `repeat` dentro de `while` | — |
| `repeat_until_anidado.c` | `return` dentro del cuerpo, `repeat` anidado, `until (1)`, cuerpo que solo hace `break` | — |
| `ciclo_siempre_retorna.c` | Funciones que solo retornan dentro de un `repeat` o de un `while (1)` (el semántico debe aceptarlas) | — |
| `error_repeat_break_sin_return.c` | `repeat` con `break` antes del `return`: la función puede no retornar (error semántico, línea 6) | — |
| `error_until_sin_repeat.c` | `until` sin su `repeat` (error sintáctico, línea 8) | — |
| `error_repeat_condicion_void.c` | Condición de `until` de tipo `void` (error semántico, línea 12) | — |
| `printf_c_porcentaje.c` | `printf` con `%c` y con `%%` | — |
| `limite_menos_32768.c` | `-32768`, `0x8000` y desbordamiento de 16 bits | — |
| `error_rango.c` | `32768` sin signo no cabe en 16 bits (error léxico, línea 8) | — |
