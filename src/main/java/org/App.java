package org;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.dao.CategoriaDao;
import org.dao.ProdutoDao;
import org.model.Categoria;
import org.model.Produto;
import org.util.ConsoleUtil;
import org.util.Exporter;

public class App {
    private static final Logger LOGGER = Logger.getLogger(App.class.getName());

    public static void main(String[] args) {
        ConsoleUtil.printBanner("Banco - Sistema de Produtos");
        ProdutoDao produtoDao = new ProdutoDao();
        CategoriaDao categoriaDao = new CategoriaDao();

        int opcao = 0;

        try (Scanner scanner = new Scanner(System.in)) {

            do {
            System.out.println("\n--- MENU DE PRODUTOS ---");
            System.out.println("1. Cadastrar Produto");
            System.out.println("2. Pesquisar Produto por Código");
            System.out.println("3. Listar Todos os Produtos");
            System.out.println("4. Atualizar Produto");
            System.out.println("5. Remover Produto");
            System.out.println("6. Listar Todas as Categorias");
            System.out.println("7. Buscar Produtos por Nome");
            System.out.println("8. Exportar Produtos para CSV");
            System.out.println("9. Estatísticas (total/valor médio)");
            System.out.println("0. Sair");

            try {
                opcao = readInt(scanner);

                switch (opcao) {
                    case 1 -> cadastrar(produtoDao, categoriaDao, scanner);
                    case 2 -> pesquisar(produtoDao, scanner);
                    case 3 -> listar(produtoDao);
                    case 4 -> atualizar(produtoDao, categoriaDao, scanner);
                    case 5 -> remover(produtoDao, scanner);
                    case 6 -> listarCategorias(categoriaDao);
                    case 7 -> buscarPorNome(produtoDao, scanner);
                    case 8 -> exportarProdutos(produtoDao);
                    case 9 -> estatisticas(produtoDao);
                    case 0 -> System.out.println("Saindo do sistema...");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (NumberFormatException e) {
                System.err.println("Por favor, digite um número válido.");
                LOGGER.log(Level.WARNING, "Entrada inválida para opção do menu", e);
            } catch (SQLException e) {
                System.err.println("Erro de banco de dados: " + e.getMessage());
                LOGGER.log(Level.SEVERE, "Erro de banco de dados", e);
            } catch (java.util.NoSuchElementException e) {
                // stdin was closed (e.g. running without an attached console).
                System.out.println("Entrada encerrada. Saindo...");
                LOGGER.log(Level.INFO, "Entrada encerrada pelo usuário", e);
                break;
            }

            } while (opcao != 0);

        } // scanner fechado automaticamente

        produtoDao.fecharConexao();
        categoriaDao.fecharConexao();
    }

    private static void cadastrar(ProdutoDao dao, CategoriaDao categoriaDao, Scanner scanner) throws SQLException {
        System.out.println("\n--- Cadastro de Novo Produto ---");
        String nome = readNonEmptyString(scanner, "Nome: ");
        String desc = readNonEmptyString(scanner, "Descrição: ");
        double valor = readDoubleNonNegative(scanner);
        int estoque = readIntNonNegative(scanner);

        Categoria categoriaEscolhida = escolherCategoria(categoriaDao, scanner);
        if (categoriaEscolhida == null) return;

        Produto produto = new Produto(nome, desc, valor, estoque);
        produto.setCategoria(categoriaEscolhida);

        dao.cadastrar(produto);
        System.out.println("Produto cadastrado com sucesso!");
        LOGGER.log(Level.INFO, "Produto cadastrado: {0}", nome);
    }

    private static void pesquisar(ProdutoDao dao, Scanner scanner) throws SQLException {
        long codigo = readLong(scanner, "Digite o código do produto para pesquisar: ");
        Produto p = dao.pesquisar(codigo);

        if (p != null) {
            System.out.println("--- Produto Encontrado ---");
            System.out.print(org.util.ConsoleUtil.formatProductDetailed(p));
        } else {
            System.out.println("Produto com o código " + codigo + " não encontrado.");
        }
    }

    private static void listar(ProdutoDao dao) throws SQLException {
        List<Produto> produtos = dao.listar();
        System.out.println("\n--- Lista de Produtos ---");
        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado.");
        } else {
            for (Produto p : produtos) {
                System.out.println(org.util.ConsoleUtil.formatProductShort(p));
            }
        }
    }

    private static void atualizar(ProdutoDao dao, CategoriaDao categoriaDao, Scanner scanner) throws SQLException {
        long codigo = readLong(scanner, "Digite o código do produto para atualizar: ");
        Produto produto = dao.pesquisar(codigo);

        if (produto == null) {
            System.out.println("Produto não encontrado.");
            return;
        }

        String novoNome = readStringAllowEmpty(scanner, "Novo Nome (" + produto.getNome() + "): ");
        if (novoNome != null && !novoNome.isEmpty()) produto.setNome(novoNome);

        String novaDesc = readStringAllowEmpty(scanner, "Nova Descrição (" + produto.getDescricao() + "): ");
        if (novaDesc != null && !novaDesc.isEmpty()) produto.setDescricao(novaDesc);

        Double novoValor = readDoubleAllowEmpty(scanner, "Novo Valor (" + produto.getValor() + "): ");
        if (novoValor != null) produto.setValor(novoValor);

        Integer novoEstoque = readIntAllowEmpty(scanner, "Novo Estoque (" + produto.getEstoque() + "): ");
        if (novoEstoque != null) produto.setEstoque(novoEstoque);

        System.out.println("Escolha a nova categoria:");
        Categoria novaCategoria = escolherCategoria(categoriaDao, scanner);
        if (novaCategoria == null) return;

        produto.setCategoria(novaCategoria);
        dao.atualizar(produto);
        System.out.println("Produto atualizado com sucesso!");
    }

    private static void remover(ProdutoDao dao, Scanner scanner) throws SQLException {
        long codigo = readLong(scanner, "Digite o código do produto para remover: ");
        dao.remover(codigo);
        System.out.println("Produto removido com sucesso!");
    }

    private static void listarCategorias(CategoriaDao dao) throws SQLException {
        List<Categoria> categorias = dao.listar();
        System.out.println("\n--- Lista de Categorias ---");
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada.");
        } else {
            for (Categoria c : categorias) {
                System.out.printf("Código: %d, Nome: %s\n", c.getCodigo(), c.getNome());
            }
        }
    }

    private static Categoria escolherCategoria(CategoriaDao categoriaDao, Scanner scanner) throws SQLException {
        System.out.println("--- Categorias Disponíveis ---");
        List<Categoria> categorias = categoriaDao.listar();
        if (categorias.isEmpty()) {
            System.out.println("Nenhuma categoria cadastrada. Cadastre uma categoria primeiro.");
            return null;
        }
        for (Categoria c : categorias) {
            System.out.printf("[%d] - %s\n", c.getCodigo(), c.getNome());
        }
        long codigoCategoria = readLong(scanner, "Escolha o código da categoria: ");

        Categoria categoriaEscolhida = new Categoria();
        categoriaEscolhida.setCodigo(codigoCategoria);
        return categoriaEscolhida;
    }

    // --- Novas funções ---
    private static void buscarPorNome(ProdutoDao dao, Scanner scanner) throws SQLException {
        String termo = readNonEmptyString(scanner, "Digite parte do nome para buscar: ");
        if (termo == null) return; // EOF or cancelled
        String termoLower = termo.toLowerCase();
        List<Produto> encontrados = dao.listar().stream()
            .filter(p -> p.getNome() != null && p.getNome().toLowerCase().contains(termoLower))
            .toList();

        System.out.println("\n--- Resultados da busca ---");
        if (encontrados.isEmpty()) {
            ConsoleUtil.warn("Nenhum produto encontrado para: " + termo);
        } else {
            encontrados.forEach(p -> System.out.println(org.util.ConsoleUtil.formatProductShort(p)));
        }
    }

    private static void exportarProdutos(ProdutoDao dao) throws SQLException {
        try {
            List<Produto> produtos = dao.listar();
            Path out = Path.of("produtos_export.csv");
            Exporter.exportProdutosCsv(produtos, out);
            ConsoleUtil.info("Exportado " + produtos.size() + " produtos para: " + out.toAbsolutePath());
        } catch (IOException e) {
            ConsoleUtil.error("Erro ao exportar produtos: " + e.getMessage());
            LOGGER.log(Level.SEVERE, "Erro ao exportar produtos", e);
        }
    }

    private static void estatisticas(ProdutoDao dao) throws SQLException {
        List<Produto> produtos = dao.listar();
        int total = produtos.size();
        double valorTotal = 0.0;
        double somaPrecos = 0.0;
        for (Produto p : produtos) {
            double v = org.util.ConsoleUtil.safeDouble(p.getValor());
            int q = org.util.ConsoleUtil.safeInt(p.getEstoque());
            valorTotal += v * q;
            somaPrecos += v;
        }
        double mediaPreco = total > 0 ? somaPrecos / total : 0.0;
        System.out.println("\n--- Estatísticas ---");
        System.out.println("Total de produtos: " + total);
        System.out.printf("Valor total em estoque: R$%.2f\n", valorTotal);
        System.out.printf("Preço médio dos produtos: R$%.2f\n", mediaPreco);
    }

    // --- Helpers de leitura/validação ---
    private static int readInt(Scanner scanner) {
        String prompt = "Escolha uma opção: ";
        while (true) {
            System.out.print(prompt);
            String line = safeNextLine(scanner);
            if (line == null) return 0; // EOF -> treat as '0' (sair)
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.err.println("Entrada inválida. Digite um número inteiro.");
                LOGGER.log(Level.WARNING, "Entrada inválida para inteiro: {0}", line);
            }
        }
    }

    // Overloads com prompts padrão para evitar mensagens redundantes do analisador
    private static double readDoubleNonNegative(Scanner scanner) {
        String prompt = "Valor: ";
        while (true) {
            System.out.print(prompt);
            String line = safeNextLine(scanner);
            if (line == null) return 0.0;
            try {
                double v = Double.parseDouble(line.trim());
                if (v < 0) {
                    System.err.println("Valor não pode ser negativo.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.err.println("Entrada inválida. Digite um número (ex: 12.50)");
            }
        }
    }

    private static int readIntNonNegative(Scanner scanner) {
        String prompt = "Estoque: ";
        while (true) {
            System.out.print(prompt);
            String line = safeNextLine(scanner);
            if (line == null) return 0;
            try {
                int v = Integer.parseInt(line.trim());
                if (v < 0) {
                    System.err.println("Número não pode ser negativo.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                System.err.println("Entrada inválida. Digite um número inteiro.");
            }
        }
    }

    private static long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = safeNextLine(scanner);
            if (line == null) return 0L;
            try {
                return Long.parseLong(line.trim());
            } catch (NumberFormatException e) {
                System.err.println("Entrada inválida. Digite um número inteiro (código).\n");
                LOGGER.log(Level.WARNING, "Entrada inválida para long: {0}", line);
            }
        }
    }

    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = safeNextLine(scanner);
            if (line == null) return null;
            if (!line.trim().isEmpty()) return line.trim();
            System.err.println("Entrada vazia. Por favor, informe um valor.");
        }
    }

    private static String readStringAllowEmpty(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String line = safeNextLine(scanner);
        if (line == null) return null;
        if (line.trim().isEmpty()) return null;
        return line.trim();
    }

    private static Double readDoubleAllowEmpty(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String line = safeNextLine(scanner);
        if (line == null || line.trim().isEmpty()) return null;
        try {
            return Double.valueOf(line.trim());
        } catch (NumberFormatException e) {
            System.err.println("Número inválido. Alteração cancelada.");
            return null;
        }
    }

    private static Integer readIntAllowEmpty(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String line = safeNextLine(scanner);
        if (line == null || line.trim().isEmpty()) return null;
        try {
            return Integer.valueOf(line.trim());
        } catch (NumberFormatException e) {
            System.err.println("Número inválido. Alteração cancelada.");
            return null;
        }
    }

    private static String safeNextLine(Scanner scanner) {
        try {
            if (!scanner.hasNextLine()) return null;
            return scanner.nextLine();
        } catch (java.util.NoSuchElementException e) {
            return null;
        }
    }
    // helpers locais mantidos apenas para leitura/validação
}