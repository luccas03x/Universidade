package com.mycompany.universidade;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Todos os comandos SQL da tabela "aluno" ficam aqui (DAO = Data Access Object).
 * Assim a classe Aluno guarda só os dados, e o Principal cuida só das telas.
 */
public class AlunoDAO {

    private final ConnectionFactory factory = new ConnectionFactory();

    public void inserir(Aluno aluno) throws SQLException {
        String sql = "INSERT INTO aluno (nome, ra, telefone, naturalidade, nota) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = factory.obtemConexao();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            preencher(ps, aluno);
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    aluno.setIdAluno(chaves.getInt(1));
                }
            }
        }
    }

    public boolean atualizar(Aluno aluno) throws SQLException {
        String sql = "UPDATE aluno SET nome = ?, ra = ?, telefone = ?, naturalidade = ?, nota = ? WHERE id_aluno = ?";
        try (Connection con = factory.obtemConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, aluno);
            ps.setInt(6, aluno.getIdAluno());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean apagar(int idAluno) throws SQLException {
        String sql = "DELETE FROM aluno WHERE id_aluno = ?";
        try (Connection con = factory.obtemConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAluno);
            return ps.executeUpdate() > 0;
        }
    }

    public Aluno buscarPorId(int idAluno) throws SQLException {
        String sql = "SELECT * FROM aluno WHERE id_aluno = ?";
        try (Connection con = factory.obtemConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idAluno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? ler(rs) : null;
            }
        }
    }

    public List<Aluno> listar() throws SQLException {
        return consultar("SELECT * FROM aluno ORDER BY nome", null);
    }

    public List<Aluno> buscarPorNome(String trecho) throws SQLException {
        return consultar("SELECT * FROM aluno WHERE nome LIKE ? ORDER BY nome", "%" + trecho + "%");
    }

    private List<Aluno> consultar(String sql, String parametro) throws SQLException {
        List<Aluno> alunos = new ArrayList<>();
        try (Connection con = factory.obtemConexao();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alunos.add(ler(rs));
                }
            }
        }
        return alunos;
    }

    private static void preencher(PreparedStatement ps, Aluno aluno) throws SQLException {
        ps.setString(1, aluno.getNome());
        ps.setLong(2, aluno.getRa());
        ps.setString(3, aluno.getTelefone());
        ps.setString(4, aluno.getNaturalidade());
        if (aluno.getNota() == null) {
            ps.setNull(5, Types.DECIMAL);
        } else {
            ps.setBigDecimal(5, aluno.getNota());
        }
    }

    private static Aluno ler(ResultSet rs) throws SQLException {
        Aluno aluno = new Aluno();
        aluno.setIdAluno(rs.getInt("id_aluno"));
        aluno.setNome(rs.getString("nome"));
        aluno.setRa(rs.getLong("ra"));
        aluno.setTelefone(rs.getString("telefone"));
        aluno.setNaturalidade(rs.getString("naturalidade"));
        BigDecimal nota = rs.getBigDecimal("nota");
        aluno.setNota(nota);
        return aluno;
    }
}
