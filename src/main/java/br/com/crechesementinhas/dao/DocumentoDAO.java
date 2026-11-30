package br.com.crechesementinhas.dao;

import br.com.crechesementinhas.model.Documento;
import br.com.crechesementinhas.util.ConnectionFactory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso ao banco para DOCUMENTOS anexados (RF-06).
 * O arquivo em si (os bytes) fica na coluna "conteudo" do banco, para aparecer em
 * qualquer computador ligado a ele. Documentos antigos podem ter só o caminho em "arquivo".
 */
public class DocumentoDAO {

        /**
     * Grava o documento e devolve o id gerado (a auditoria precisa dele).
     * Usa a conexão da Transacao: não abre, não fecha e não faz commit.
     */
    public int inserir(Connection conexao, Documento d) throws SQLException {
        String sql = """
                INSERT INTO documento (id_matricula, nome, tipo, arquivo, data, status, conteudo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id_documento
                """;
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setInt(1, d.getIdMatricula());
            ps.setString(2, d.getNome());
            ps.setString(3, d.getTipo());
            ps.setString(4, d.getArquivo());
            ps.setDate(5, Date.valueOf(d.getData()));
            ps.setString(6, d.getStatus());
            ps.setBytes(7, d.getConteudo());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("id_documento");
            }
        }
    }
    
    /** Lista os documentos anexados à matrícula. */
    public List<Documento> listarPorMatricula(int idMatricula) throws SQLException {
        String sql = """
                SELECT id_documento, id_matricula, nome, tipo, arquivo, data, status
                FROM documento
                WHERE id_matricula = ?
                ORDER BY data DESC, id_documento DESC
                """;
        List<Documento> lista = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMatricula);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Documento d = new Documento();
                    d.setIdDocumento(rs.getInt("id_documento"));
                    d.setIdMatricula(rs.getInt("id_matricula"));
                    d.setNome(rs.getString("nome"));
                    d.setTipo(rs.getString("tipo"));
                    d.setArquivo(rs.getString("arquivo"));
                    d.setData(rs.getDate("data").toLocalDate());
                    d.setStatus(rs.getString("status"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }
    
        /**
     * Muda o status (ex.: de ENTREGUE para VALIDADO).
     * Usa a conexão da Transacao: não abre, não fecha e não faz commit.
     */
    public void alterarStatus(Connection conexao, int idDocumento, String novoStatus) throws SQLException {
        String sql = "UPDATE documento SET status = ? WHERE id_documento = ?";
        try (PreparedStatement ps = conexao.prepareStatement(sql)) {
            ps.setString(1, novoStatus);
            ps.setInt(2, idDocumento);
            ps.executeUpdate();
        }
    }

    /**
     * Busca os bytes do arquivo de um documento.
     * Devolve null se o documento não existe ou é antigo (sem conteúdo no banco).
     */
    public byte[] buscarConteudo(int idDocumento) throws SQLException {
        String sql = "SELECT conteudo FROM documento WHERE id_documento = ?";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDocumento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getBytes("conteudo") : null;
            }
        }
    }
}
