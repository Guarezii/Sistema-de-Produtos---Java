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

@SuppressWarnings({"SqlNoDataSourceInspection", "unused"})
public class CategoriaDao {

    private static final Logger LOGGER = Logger.getLogger(CategoriaDao.class.getName());

    public CategoriaDao() {
        // Conexões são obtidas por método
    }

    public List<Categoria> listar() throws SQLException {
        String sql = "SELECT * FROM TB_CATEGORIA ORDER BY NM_CATEGORIA";
        List<Categoria> categorias = new ArrayList<>();

        try (Connection conexao = ConnectionFactory.getConnection();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Categoria categoria = new Categoria(
                        rs.getLong("CD_CATEGORIA"),
                        rs.getString("NM_CATEGORIA"),
                        rs.getString("DS_CATEGORIA")
                );
                categorias.add(categoria);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao listar categorias", e);
            throw e;
        }
        return categorias;
    }

    public void fecharConexao() {
        LOGGER.fine("fecharConexao() chamado — conexões são gerenciadas por método.");
    }
}