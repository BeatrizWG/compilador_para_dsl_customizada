package com.uepb.semantico;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class TestesRunner {
    private static int ok = 0;
    private static int falhas = 0;

    public static void main(String[] args) throws Exception {
        Path base = Paths.get(args.length > 0 ? args[0] : "tests/semantico");

        for (Path p : listar(base.resolve("validos"))) {
            String esperado = new String(Files.readAllBytes(Paths.get(p.toString().replace(".dsl", ".esperado"))), StandardCharsets.UTF_8);
            try {
                String obtido = rodar(p);
                conferir(p, normalizar(obtido).equals(normalizar(esperado)), "saida diferente.\n--- obtido:\n" + obtido + "--- esperado:\n" + esperado);
            } catch (RuntimeException e) {
                conferir(p, false, "nao deveria dar erro: " + e.getMessage());
            }
        }
        for (Path p : listar(base.resolve("invalidos"))) {
            try {
                rodar(p);
                conferir(p, false, "deveria dar erro semantico");
            } catch (ErroSemantico e) {
                conferir(p, true, "");
                System.out.println("      " + e.getMessage());
            } catch (RuntimeException e) {
                conferir(p, false, "erro de outro tipo: " + e);
            }
        }
        for (Path p : listar(base.resolve("execucao"))) {
            try {
                rodar(p);
                conferir(p, false, "deveria dar erro de execucao");
            } catch (ErroExecucao e) {
                conferir(p, true, "");
                System.out.println("      " + e.getMessage());
            } catch (RuntimeException e) {
                conferir(p, false, "erro de outro tipo: " + e);
            }
        }
        System.out.println("\n" + ok + " passaram, " + falhas + " falharam");
        System.exit(falhas == 0 ? 0 : 1);
    }

    private static String rodar(Path arquivo) throws Exception {
        String codigo = new String(Files.readAllBytes(arquivo), StandardCharsets.UTF_8);
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ExecutorDSL.executar(codigo, new PrintStream(buffer, true, "UTF-8"));
        return buffer.toString("UTF-8");
    }

    private static void conferir(Path p, boolean passou, String detalhe) {
        if (passou) {
            ok++;
            System.out.println("[OK]    " + p.getFileName());
        } else {
            falhas++;
            System.out.println("[FALHA] " + p.getFileName() + ": " + detalhe);
        }
    }

    private static String normalizar(String s) {
        return s.replace("\r\n", "\n").trim();
    }

    private static List<Path> listar(Path pasta) throws Exception {
        List<Path> arquivos = new ArrayList<>();
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(pasta, "*.dsl")) {
            for (Path p : ds) {
                arquivos.add(p);
            }
        }
        Collections.sort(arquivos);
        return arquivos;
    }
}
