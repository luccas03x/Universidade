package com.mycompany.universidade;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexões com o banco de dados.
 *
 * Os dados de acesso não ficam mais escritos no código. Eles são lidos, nesta ordem:
 *   1. das variáveis de ambiente DB_URL, DB_USUARIO e DB_SENHA;
 *   2. do arquivo db.properties, na pasta onde o programa é executado;
 *   3. dos valores padrão abaixo (MySQL local, usuário root, sem senha).
 */
public class ConnectionFactory {

    private static final String URL_PADRAO =
            "jdbc:mysql://localhost:3306/universidade?useTimezone=true&serverTimezone=UTC";
    private static final String USUARIO_PADRAO = "root";
    private static final String SENHA_PADRAO = "";

    private final String url;
    private final String usuario;
    private final String senha;

    public ConnectionFactory() {
        Properties arquivo = lerArquivo(Path.of("db.properties"));
        this.url = escolher("DB_URL", arquivo.getProperty("url"), URL_PADRAO);
        this.usuario = escolher("DB_USUARIO", arquivo.getProperty("usuario"), USUARIO_PADRAO);
        this.senha = escolher("DB_SENHA", arquivo.getProperty("senha"), SENHA_PADRAO);
    }

    public Connection obtemConexao() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    private static String escolher(String variavel, String doArquivo, String padrao) {
        String doAmbiente = System.getenv(variavel);
        if (doAmbiente != null && !doAmbiente.isBlank()) {
            return doAmbiente;
        }
        if (doArquivo != null && !doArquivo.isBlank()) {
            return doArquivo.trim();
        }
        return padrao;
    }

    private static Properties lerArquivo(Path caminho) {
        Properties props = new Properties();
        if (Files.exists(caminho)) {
            try (InputStream in = Files.newInputStream(caminho)) {
                props.load(in);
            } catch (IOException ex) {
                System.err.println("Não foi possível ler " + caminho + ": " + ex.getMessage());
            }
        }
        return props;
    }
}
