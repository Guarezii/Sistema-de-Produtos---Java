package org.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.factory.ConnectionFactory;
import org.model.Categoria;
import org.model.Produto;

@SuppressWarnings({"SqlNoDataSourceInspection", "unused"})
public class ProdutoDao {

    private static final Logger LOGGER = Logger.getLogger(ProdutoDao.class.getName());

    public ProdutoDao() {
        // Conexões são obtidas por método via try-with-resources
    }

    public void cadastrar(Produto produto) throws SQLException {
        // ATUALIZADO: Agora inclui o CD_CATEGORIA no INSERT
        //noinspection SqlNoDataSourceInspection
        String sql = "INSERT INTO TB_PRODUTO (CD_PRODUTO, NM_PRODUTO, DS_PRODUTO, VL_PRODUTO, NR_PRODUTO, CD_CATEGORIA) " +
                "VALUES (SQ_PRODUTO.NEXTVAL, ?, ?, ?, ?, ?)";

        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getValor());
            stmt.setInt(4, produto.getEstoque());
            // Pega o código da categoria de dentro do objeto Produto (pode ser nulo)
            if (produto.getCategoria() != null && produto.getCategoria().getCodigo() != null) {
                stmt.setLong(5, produto.getCategoria().getCodigo());
            } else {
                stmt.setNull(5, java.sql.Types.BIGINT);
            }
            stmt.executeUpdate();
            LOGGER.log(Level.INFO, "Produto cadastrado: {0}", produto.getNome());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao cadastrar produto: " + produto.getNome(), e);
            throw e;
        }
    }

    public Produto pesquisar(long codigo) throws SQLException {
        // ATUALIZADO: Usa LEFT JOIN para buscar os dados da categoria junto com o produto
        //noinspection SqlNoDataSourceInspection
        String sql = "SELECT p.*, c.NM_CATEGORIA, c.DS_CATEGORIA " +
                "FROM TB_PRODUTO p " +
                "LEFT JOIN TB_CATEGORIA c ON p.CD_CATEGORIA = c.CD_CATEGORIA " +
                "WHERE p.CD_PRODUTO = ?";
        Produto produto = null;

        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setLong(1, codigo);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    // Monta o objeto Categoria
                    Categoria categoria = null;
                    Object cdCat = rs.getObject("CD_CATEGORIA");
                    if (cdCat != null) {
                        categoria = new Categoria();
                        categoria.setCodigo(rs.getLong("CD_CATEGORIA"));
                        categoria.setNome(rs.getString("NM_CATEGORIA"));
                        categoria.setDescricao(rs.getString("DS_CATEGORIA"));
                    }

                    // Monta o objeto Produto e associa a categoria a ele
                    produto = new Produto();
                    produto.setCodigo(rs.getLong("CD_PRODUTO"));
                    produto.setNome(rs.getString("NM_PRODUTO"));
                    produto.setDescricao(rs.getString("DS_PRODUTO"));
                    produto.setValor(rs.getDouble("VL_PRODUTO"));
                    produto.setEstoque(rs.getInt("NR_PRODUTO"));
                    produto.setCategoria(categoria);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao pesquisar produto com código: " + codigo, e);
            throw e;
        }
        return produto;
    }

    public List<Produto> listar() throws SQLException {
        // ATUALIZADO: Usa LEFT JOIN para buscar os dados da categoria
        //noinspection SqlNoDataSourceInspection
        String sql = "SELECT p.*, c.NM_CATEGORIA, c.DS_CATEGORIA " +
                "FROM TB_PRODUTO p " +
                "LEFT JOIN TB_CATEGORIA c ON p.CD_CATEGORIA = c.CD_CATEGORIA " +
                "ORDER BY p.NM_PRODUTO";
        List<Produto> lista = new ArrayList<>();

        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                // Monta o objeto Categoria
                Categoria categoria = null;
                Object cdCatObj = rs.getObject("CD_CATEGORIA");
                if (cdCatObj != null) {
                    categoria = new Categoria(
                        rs.getLong("CD_CATEGORIA"),
                        rs.getString("NM_CATEGORIA"),
                        rs.getString("DS_CATEGORIA")
                    );
                }

                // Monta o objeto Produto e associa a categoria a ele
                Produto produto = new Produto(
                    rs.getLong("CD_PRODUTO"),
                    rs.getString("NM_PRODUTO"),
                    rs.getString("DS_PRODUTO"),
                    rs.getDouble("VL_PRODUTO"),
                    rs.getInt("NR_PRODUTO"),
                    categoria
                );
                lista.add(produto);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao listar produtos", e);
            throw e;
        }
        return lista;
    }

    public void atualizar(Produto produto) throws SQLException {
        // ATUALIZADO: Agora também atualiza o CD_CATEGORIA
        //noinspection SqlNoDataSourceInspection
        String sql = "UPDATE TB_PRODUTO SET NM_PRODUTO = ?, DS_PRODUTO = ?, VL_PRODUTO = ?, NR_PRODUTO = ?, CD_CATEGORIA = ? " +
                "WHERE CD_PRODUTO = ?";

        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getValor());
            stmt.setInt(4, produto.getEstoque());
            if (produto.getCategoria() != null && produto.getCategoria().getCodigo() != null) {
                stmt.setLong(5, produto.getCategoria().getCodigo());
            } else {
                stmt.setNull(5, java.sql.Types.BIGINT);
            }
            stmt.setLong(6, produto.getCodigo());
            stmt.executeUpdate();
            LOGGER.log(Level.INFO, "Produto atualizado: {0}", produto.getCodigo());
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao atualizar produto: " + produto.getCodigo(), e);
            throw e;
        }
    }

    public void remover(long codigo) throws SQLException {
        // Sem alterações aqui
        //noinspection SqlNoDataSourceInspection
        String sql = "DELETE FROM TB_PRODUTO WHERE CD_PRODUTO = ?";

        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setLong(1, codigo);
            stmt.executeUpdate();
            LOGGER.log(Level.INFO, "Produto removido: {0}", codigo);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao remover produto: " + codigo, e);
            throw e;
        }
    }

    public void fecharConexao() {
        // Agora gerenciamos conexões por método com try-with-resources.
        LOGGER.fine("fecharConexao() chamado — conexões são gerenciadas por método.");
    }
}