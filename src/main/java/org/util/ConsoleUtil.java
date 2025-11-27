package org.util;

import java.text.DecimalFormat;

import org.model.Produto;

public class ConsoleUtil {
    // Códigos ANSI (funcionam em terminais que suportam ANSI)
    public static final String RESET = "\u001B[0m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";

    public static void printBanner(String title) {
        String banner = """
            == Banco - Sistema de Produtos ==
            =================================
            """;
        System.out.println(CYAN + banner + RESET);
        System.out.println(GREEN + "== " + title + " ==" + RESET + "\n");
    }

    public static void info(String msg) {
        System.out.println(GREEN + msg + RESET);
    }

    public static void warn(String msg) {
        System.out.println(YELLOW + msg + RESET);
    }

    public static void error(String msg) {
        System.out.println(RED + msg + RESET);
    }

    // Helpers para evitar unboxing nulo (reutilizáveis)
    public static long safeLong(Long l) {
        return l == null ? 0L : l;
    }

    public static double safeDouble(Double d) {
        return d == null ? 0.0 : d;
    }

    public static int safeInt(Integer i) {
        return i == null ? 0 : i;
    }

    // Formatação de produtos para exibição
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");

    public static String formatProductShort(Produto p) {
        String nomeCategoria = (p.getCategoria() != null && p.getCategoria().getNome() != null) ? p.getCategoria().getNome() : "Sem Categoria";
        long codigoVal = safeLong(p.getCodigo());
        double valorVal = safeDouble(p.getValor());
        int estoqueVal = safeInt(p.getEstoque());
        return String.format("Cód: %d, Nome: %s, Valor: R$%s, Estoque: %d, Categoria: %s",
                codigoVal, p.getNome(), MONEY.format(valorVal), estoqueVal, nomeCategoria);
    }

    public static String formatProductDetailed(Produto p) {
        String nomeCategoria = (p.getCategoria() != null && p.getCategoria().getNome() != null) ? p.getCategoria().getNome() : "Sem Categoria";
        long codigoVal = safeLong(p.getCodigo());
        double valorVal = safeDouble(p.getValor());
        int estoqueVal = safeInt(p.getEstoque());
        return String.format("Código: %d\\nNome: %s\\nDescrição: %s\\nValor: R$%s\\nEstoque: %d\\nCategoria: %s\\n",
                codigoVal, p.getNome(), p.getDescricao(), MONEY.format(valorVal), estoqueVal, nomeCategoria);
    }
}
