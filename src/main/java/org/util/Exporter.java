package org.util;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.model.Produto;

public class Exporter {

    public static void exportProdutosCsv(List<Produto> produtos, Path path) throws IOException {
        Files.createDirectories(path.getParent() == null ? Path.of(".") : path.getParent());
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(path))) {
            pw.println("codigo,nome,descricao,valor,estoque,categoria");
            for (Produto p : produtos) {
                String nomeCat = (p.getCategoria() != null && p.getCategoria().getNome() != null) ? p.getCategoria().getNome() : "";
                // Evitar unboxing nulo: obter valores primitivos com defaults
                long codigo = ConsoleUtil.safeLong(p.getCodigo());
                double valor = ConsoleUtil.safeDouble(p.getValor());
                int estoque = ConsoleUtil.safeInt(p.getEstoque());
                // Escape simples de vírgulas básicos
                String line = String.format("%d,\"%s\",\"%s\",%.2f,%d,\"%s\"",
                        codigo,
                        safe(p.getNome()),
                        safe(p.getDescricao()),
                        valor,
                        estoque,
                        safe(nomeCat)
                );
                pw.println(line);
            }
        }
    }

    private static String safe(String s) {
        // RFC4180: escape double quotes by doubling them inside a quoted field
        if (s == null) return "";
        return s.replace("\"", "\"\"");
    }

    // Using ConsoleUtil helpers for numeric defaults
}
