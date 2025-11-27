package org.view;

import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.dao.ProdutoDao;
import org.model.Produto;

public class CadastroProdutoView {
    private static final Logger LOGGER = Logger.getLogger(CadastroProdutoView.class.getName());

    public static void main(String[] args) {
        ProdutoDao dao = new ProdutoDao();
        try {
            Produto produto = new Produto("Calça Jeans", "Calça Jeans azul", 50.0, 10);
            dao.cadastrar(produto);
            System.out.println("Produto cadastrado!");
            LOGGER.log(Level.INFO, "Produto cadastrado via CadastroProdutoView: {0}", produto.getNome());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao cadastrar produto via view", e);
            System.err.println("Erro ao cadastrar produto: " + e.getMessage());
        } finally {
            dao.fecharConexao();
        }
    }
}