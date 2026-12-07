package org.example;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import org.example.Generacion.GeneradorIR;
import org.example.Semantico.CheckLexer;
import org.example.Semantico.Semantico;
import org.example.errores.ErrorCompilacion;
import org.example.errores.ErrorInterno;
import org.example.errores.ErrorSemantico;
import org.example.errores.EscuchaErrores;
import org.example.parser.MicroCLexer;
import org.example.parser.MicroCParser;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.DefaultHighlighter;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class frontend extends JFrame {

    private final JButton btnCargar = new JButton("Cargar");
    private final JButton btnCompilar = new JButton("Compilar");
    private final JButton btnEjecutar = new JButton("Ejecutar");
    private final JLabel lblArchivo = new JLabel("-");

    private final JTabbedPane pestanas = new JTabbedPane();
    private final JTextArea editor = new JTextArea();
    private final JTextArea lineas = new JTextArea("1");
    private final JTextArea txtIR = new JTextArea();
    private final JTextArea txtIROpt = new JTextArea();
    private final JTextArea consola = new JTextArea();
    private final JTextField entrada = new JTextField();

    private File archivo;      // archivo .c cargado
    private File archivoLL;    // ultimo .ll generado
    private volatile Process proceso; // programa corriendo con lli
    private Object marcaError;

    public frontend() {
        super("Compilador Micro-C");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.setBackground(new Color(0, 102, 102));
        lblArchivo.setForeground(Color.WHITE);
        barra.add(btnCargar);
        barra.add(btnCompilar);
        barra.add(btnEjecutar);
        barra.add(lblArchivo);
        btnCompilar.setEnabled(false);
        btnEjecutar.setEnabled(false);

        Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 14);
        editor.setFont(mono);
        lineas.setFont(mono);
        txtIR.setFont(mono);
        txtIROpt.setFont(mono);
        consola.setFont(mono);
        lineas.setEditable(false);
        lineas.setBackground(Color.LIGHT_GRAY);
        txtIR.setEditable(false);
        txtIROpt.setEditable(false);
        consola.setEditable(false);
        entrada.setEnabled(false);

        // numeros de linea a la izquierda del editor
        editor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { actualizarLineas(); }
            public void removeUpdate(DocumentEvent e) { actualizarLineas(); }
            public void changedUpdate(DocumentEvent e) { }
        });
        JScrollPane scrollEditor = new JScrollPane(editor);
        scrollEditor.setRowHeaderView(lineas);

        JPanel panelOpt = new JPanel(new BorderLayout());
        panelOpt.add(new JLabel(" Optimización: Constant Folding (plegado de constantes)"), BorderLayout.NORTH);
        panelOpt.add(new JScrollPane(txtIROpt), BorderLayout.CENTER);

        JPanel panelConsola = new JPanel(new BorderLayout());
        panelConsola.add(new JScrollPane(consola), BorderLayout.CENTER);
        JPanel filaEntrada = new JPanel(new BorderLayout());
        filaEntrada.add(new JLabel(" Entrada: "), BorderLayout.WEST);
        filaEntrada.add(entrada, BorderLayout.CENTER);
        panelConsola.add(filaEntrada, BorderLayout.SOUTH);

        pestanas.addTab("Fuente", scrollEditor);
        pestanas.addTab("IR", new JScrollPane(txtIR));
        pestanas.addTab("IR optimizado", panelOpt);
        pestanas.addTab("Consola", panelConsola);
        pestanas.setPreferredSize(new Dimension(900, 600));

        add(barra, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);

        btnCargar.addActionListener(e -> cargar());
        btnCompilar.addActionListener(e -> compilar());
        btnEjecutar.addActionListener(e -> ejecutar());
        entrada.addActionListener(e -> enviarEntrada());

        // si se cierra la ventana se mata el programa que este corriendo
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (proceso != null) proceso.destroyForcibly();
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    private void actualizarLineas() {
        String texto = "1";
        for (int i = 2; i <= editor.getLineCount(); i++) {
            texto += "\n" + i;
        }
        lineas.setText(texto);
    }

    private void cargar() {
        JFileChooser fc = new JFileChooser(archivo != null ? archivo.getParentFile() : null);
        fc.setFileFilter(new FileNameExtensionFilter("Micro-C (*.c, *.mc, *.txt)", "c", "mc", "txt"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        archivo = fc.getSelectedFile();
        try {
            quitarError();
            editor.setText(Files.readString(archivo.toPath(), StandardCharsets.UTF_8));
            editor.setCaretPosition(0);
        } catch (IOException ex) {
            consola.setText("No se pudo leer el archivo: " + ex.getMessage() + "\n");
            pestanas.setSelectedIndex(3);
            return;
        }
        archivoLL = null;
        lblArchivo.setText(archivo.getName());
        txtIR.setText("");
        txtIROpt.setText("");
        consola.setText("");
        btnCompilar.setEnabled(true);
        btnEjecutar.setEnabled(false);
        pestanas.setSelectedIndex(0);
    }

    private void compilar() {
        quitarError();
        consola.setText("");
        txtIR.setText("");
        txtIROpt.setText("");
        archivoLL = null;
        btnEjecutar.setEnabled(false);
        pestanas.setSelectedIndex(3);

        try {
            EscuchaErrores escucha = new EscuchaErrores();
            MicroCLexer lexer = new MicroCLexer(CharStreams.fromString(editor.getText()));
            lexer.removeErrorListeners();
            lexer.addErrorListener(escucha);
            MicroCParser parser = new MicroCParser(new CommonTokenStream(lexer));
            parser.removeErrorListeners();
            parser.addErrorListener(escucha);

            ParseTree tree = parser.program();
            new CheckLexer().visit(tree);
            Semantico s = new Semantico();
            s.visit(tree);

            // IR normal (es el que se guarda y se ejecuta)
            String ir = new GeneradorIR(s.getTabla()).generar(tree);
            // IR con constant folding, solo se muestra
            GeneradorIR opt = new GeneradorIR(s.getTabla(), true);
            String irOpt = opt.generar(tree);

            String nombre = archivo.getName().replaceFirst("\\.[^.]+$", "") + ".ll";
            File salida = new File(archivo.getParentFile(), nombre);
            Files.writeString(salida.toPath(), ir, StandardCharsets.UTF_8);

            txtIR.setText(ir);
            txtIR.setCaretPosition(0);
            txtIROpt.setText("; Constant Folding: " + opt.getPlegadas()
                    + " operaciones calculadas en compilación\n\n" + irOpt);
            txtIROpt.setCaretPosition(0);
            archivoLL = salida;
            consola.append("Compilación exitosa. IR guardado en " + salida.getAbsolutePath() + "\n");
            btnEjecutar.setEnabled(proceso == null);

        } catch (ErrorCompilacion ex) {
            consola.append(ex.getMessage() + "\n");
            marcarError(ex.getLinea(), ex.getColumna());
        } catch (ErrorSemantico ex) {
            consola.append(ex.getMessage() + "\n");
            marcarError(ex.getLinea(), ex.getColumna());
        } catch (IOException ex) {
            consola.append("No se pudo guardar el .ll: " + ex.getMessage() + "\n");
        } catch (Exception ex) {
            // si llega aqui es un bug del compilador, no del programa
            String detalle = (ex instanceof ErrorInterno) ? ex.getMessage() : ex.toString();
            consola.append("Error interno del compilador: " + detalle + "\n");
            ex.printStackTrace();
        }
    }

    // pinta la linea del error y pone el cursor ahi
    private void marcarError(int linea, int columna) {
        if (linea <= 0) return;
        try {
            int i = Math.min(linea, editor.getLineCount()) - 1;
            int inicio = editor.getLineStartOffset(i);
            int fin = editor.getLineEndOffset(i);
            marcaError = editor.getHighlighter().addHighlight(inicio, fin,
                    new DefaultHighlighter.DefaultHighlightPainter(Color.PINK));
            editor.setCaretPosition(Math.min(inicio + Math.max(columna - 1, 0), fin));
        } catch (Exception ignored) {
        }
        pestanas.setSelectedIndex(0);
        editor.requestFocusInWindow();
    }

    private void quitarError() {
        if (marcaError != null) {
            editor.getHighlighter().removeHighlight(marcaError);
            marcaError = null;
        }
    }

    // ---------------- Ejecutar (clang + lli) ----------------

    private void ejecutar() {
        if (archivoLL == null || proceso != null) return;
        pestanas.setSelectedIndex(3);

        File runtimeC = buscarRuntime();
        if (runtimeC == null) {
            escribir("\nNo se encontró runtime/runtime.c\n");
            return;
        }
        File runtimeLL = new File(runtimeC.getParentFile(), "runtime.ll");
        File ll = archivoLL;

        btnEjecutar.setEnabled(false);
        escribir("\n");

        // se corre en otro hilo para no congelar la ventana
        Thread hilo = new Thread(() -> {
            try {
                if (compilarRuntime(runtimeC, runtimeLL)) {
                    correrLli(ll, runtimeLL);
                }
            } finally {
                SwingUtilities.invokeLater(() -> {
                    entrada.setEnabled(false);
                    btnEjecutar.setEnabled(archivoLL != null);
                });
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }

    // clang -S -emit-llvm runtime.c -o runtime.ll (solo si runtime.c cambio)
    private boolean compilarRuntime(File runtimeC, File runtimeLL) {
        if (runtimeLL.isFile() && runtimeLL.lastModified() >= runtimeC.lastModified()) {
            return true;
        }
        escribir("Generando runtime.ll con clang...\n");
        try {
            Process clang = new ProcessBuilder("clang", "-S", "-emit-llvm",
                    "-Wno-format-security", "-Wno-deprecated-declarations",
                    runtimeC.getAbsolutePath(), "-o", runtimeLL.getAbsolutePath())
                    .directory(runtimeC.getParentFile())
                    .redirectErrorStream(true)
                    .start();
            clang.getOutputStream().close();
            String salida = new String(clang.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int codigo = clang.waitFor();
            if (codigo != 0) {
                escribir(salida + "\nclang falló con código " + codigo + "\n");
                return false;
            }
            return true;
        } catch (IOException ex) {
            escribir("No se encontró clang (revisar que LLVM esté en el PATH)\n");
            return false;
        } catch (InterruptedException ex) {
            return false;
        }
    }

    // lli --extra-module=runtime.ll programa.ll
    private void correrLli(File ll, File runtimeLL) {
        Process p;
        try {
            p = new ProcessBuilder("lli", "--extra-module=" + runtimeLL.getAbsolutePath(), ll.getAbsolutePath())
                    .directory(ll.getParentFile())
                    .redirectErrorStream(true)
                    .start();
        } catch (IOException ex) {
            escribir("No se encontró lli (revisar que LLVM esté en el PATH)\n");
            return;
        }
        proceso = p;
        escribir("Ejecutando " + ll.getName() + " con lli\n\n");
        SwingUtilities.invokeLater(() -> {
            entrada.setEnabled(true);
            entrada.requestFocusInWindow();
        });

        // se lee por bloques y no por lineas, asi salen los printf sin \n
        try (InputStreamReader lector = new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8)) {
            char[] buf = new char[1024];
            int n;
            while ((n = lector.read(buf)) != -1) {
                escribir(new String(buf, 0, n));
            }
        } catch (IOException ignored) {
        }

        try {
            escribir("\nEl programa terminó con código " + p.waitFor() + "\n");
        } catch (InterruptedException ex) {
            p.destroyForcibly();
        } finally {
            proceso = null;
        }
    }

    // lo que se escribe en el campo de entrada se manda al scanf del programa
    private void enviarEntrada() {
        Process p = proceso;
        if (p == null) return;
        String linea = entrada.getText();
        entrada.setText("");
        escribir(linea + "\n");
        try {
            p.getOutputStream().write((linea + System.lineSeparator()).getBytes(StandardCharsets.UTF_8));
            p.getOutputStream().flush();
        } catch (IOException ex) {
            escribir("No se pudo enviar la entrada: " + ex.getMessage() + "\n");
        }
    }

    // busca runtime/runtime.c subiendo carpetas desde el directorio actual y desde el archivo
    private File buscarRuntime() {
        File[] inicios = { new File(System.getProperty("user.dir")), archivo.getAbsoluteFile().getParentFile() };
        for (File dir : inicios) {
            for (File d = dir; d != null; d = d.getParentFile()) {
                File f = new File(d, "runtime/runtime.c");
                if (f.isFile()) return f;
            }
        }
        return null;
    }

    // se puede llamar desde cualquier hilo
    private void escribir(String texto) {
        SwingUtilities.invokeLater(() -> {
            consola.append(texto);
            consola.setCaretPosition(consola.getDocument().getLength());
        });
    }
}
