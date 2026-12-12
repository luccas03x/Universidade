package com.mycompany.universidade;

import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;

/**
 * Menu do sistema, feito com as janelas do JOptionPane.
 */
public class Principal {

    private static final String TITULO = "Universidade";
    private static final String MENU = """
            Escolha uma opção:

            1 - Cadastrar aluno
            2 - Atualizar aluno
            3 - Apagar aluno
            4 - Listar alunos
            5 - Buscar aluno pelo nome
            0 - Sair
            """;

    private static final AlunoDAO dao = new AlunoDAO();

    /** Usada quando a pessoa clica em "Cancelar" numa das perguntas. */
    private static class Cancelado extends Exception {
        private static final long serialVersionUID = 1L;
    }

    public static void main(String[] args) {
        // Botões das janelas em português, em qualquer computador
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");

        int opcao;
        do {
            String resposta = JOptionPane.showInputDialog(null, MENU, TITULO, JOptionPane.QUESTION_MESSAGE);
            if (resposta == null) {
                break; // fechou a janela ou clicou em Cancelar
            }
            opcao = converterOpcao(resposta);
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> atualizar();
                    case 3 -> apagar();
                    case 4 -> mostrarLista("Alunos cadastrados", dao.listar());
                    case 5 -> buscar();
                    case 0 -> { }
                    default -> erro("Opção inválida.");
                }
            } catch (Cancelado ex) {
                // volta para o menu
            } catch (SQLIntegrityConstraintViolationException ex) {
                erro("Já existe um aluno com esse RA.");
            } catch (SQLException ex) {
                erro("Erro no banco de dados:\n" + ex.getMessage());
            }
        } while (opcao != 0);
    }

    private static void cadastrar() throws SQLException, Cancelado {
        Aluno aluno = new Aluno();
        perguntarDados(aluno);
        dao.inserir(aluno);
        aviso("Aluno cadastrado com o ID " + aluno.getIdAluno() + ".");
    }

    private static void atualizar() throws SQLException, Cancelado {
        Aluno aluno = pedirAlunoPeloId("Digite o ID do aluno que vai ser atualizado:");
        if (aluno == null) {
            return;
        }
        perguntarDados(aluno);
        dao.atualizar(aluno);
        aviso("Dados de " + aluno.getNome() + " atualizados.");
    }

    private static void apagar() throws SQLException, Cancelado {
        Aluno aluno = pedirAlunoPeloId("Digite o ID do aluno que vai ser apagado:");
        if (aluno == null) {
            return;
        }
        int confirmacao = JOptionPane.showConfirmDialog(null,
                "Apagar " + aluno.getNome() + " (RA " + aluno.getRa() + ")?\nIsso não pode ser desfeito.",
                TITULO, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacao == JOptionPane.YES_OPTION) {
            dao.apagar(aluno.getIdAluno());
            aviso("Aluno apagado.");
        }
    }

    private static void buscar() throws SQLException, Cancelado {
        String trecho = perguntarTexto("Digite o nome (ou parte dele):", "", true);
        mostrarLista("Busca por \"" + trecho + "\"", dao.buscarPorNome(trecho));
    }

    /**
     * Pergunta os dados um por um. No caso da atualização, cada campo já vem
     * preenchido com o valor atual, e é só apertar OK para manter.
     */
    private static void perguntarDados(Aluno aluno) throws Cancelado {
        aluno.setNome(perguntarTexto("Nome do aluno:", aluno.getNome(), true));
        aluno.setRa(perguntarRa(aluno.getRa()));
        aluno.setTelefone(perguntarTexto("Telefone (opcional):", aluno.getTelefone(), false));
        aluno.setNaturalidade(perguntarTexto("Naturalidade, a cidade onde nasceu (opcional):",
                aluno.getNaturalidade(), false));
        aluno.setNota(perguntarNota(aluno.getNota()));
    }

    private static Aluno pedirAlunoPeloId(String mensagem) throws SQLException, Cancelado {
        while (true) {
            String texto = perguntarTexto(mensagem, "", true);
            try {
                Aluno aluno = dao.buscarPorId(Integer.parseInt(texto));
                if (aluno == null) {
                    erro("Nenhum aluno com o ID " + texto + ". Use a opção 4 para ver os IDs.");
                    return null;
                }
                return aluno;
            } catch (NumberFormatException ex) {
                erro("O ID precisa ser um número inteiro.");
            }
        }
    }

    private static String perguntarTexto(String mensagem, String atual, boolean obrigatorio) throws Cancelado {
        while (true) {
            String texto = (String) JOptionPane.showInputDialog(null, mensagem, TITULO,
                    JOptionPane.PLAIN_MESSAGE, null, null, atual == null ? "" : atual);
            if (texto == null) {
                throw new Cancelado();
            }
            texto = texto.trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            if (!obrigatorio) {
                return null;
            }
            erro("Esse campo é obrigatório.");
        }
    }

    private static long perguntarRa(long atual) throws Cancelado {
        while (true) {
            String texto = perguntarTexto("RA (só números):", atual == 0 ? "" : String.valueOf(atual), true);
            try {
                long ra = Long.parseLong(texto);
                if (ra > 0) {
                    return ra;
                }
            } catch (NumberFormatException ex) {
                // cai no aviso abaixo
            }
            erro("O RA precisa ser um número positivo, sem pontos ou traços.");
        }
    }

    private static BigDecimal perguntarNota(BigDecimal atual) throws Cancelado {
        while (true) {
            String texto = perguntarTexto("Nota, de 0 a 10 (opcional):",
                    atual == null ? "" : atual.toPlainString(), false);
            if (texto == null) {
                return null;
            }
            try {
                BigDecimal nota = new BigDecimal(texto.replace(',', '.')).setScale(1, RoundingMode.HALF_UP);
                if (nota.compareTo(BigDecimal.ZERO) >= 0 && nota.compareTo(BigDecimal.TEN) <= 0) {
                    return nota;
                }
            } catch (NumberFormatException ex) {
                // cai no aviso abaixo
            }
            erro("A nota precisa ser um número de 0 a 10, como 7,5.");
        }
    }

    private static void mostrarLista(String titulo, List<Aluno> alunos) {
        if (alunos.isEmpty()) {
            aviso("Nenhum aluno encontrado.");
            return;
        }
        StringBuilder texto = new StringBuilder(String.format("%-4s %-22s %-12s %-16s %-20s %5s%n",
                "ID", "Nome", "RA", "Telefone", "Naturalidade", "Nota"));
        for (Aluno aluno : alunos) {
            texto.append(aluno).append('\n');
        }
        texto.append('\n').append(alunos.size()).append(alunos.size() == 1 ? " aluno" : " alunos");

        JTextArea area = new JTextArea(texto.toString());
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JScrollPane rolagem = new JScrollPane(area);
        rolagem.setPreferredSize(new java.awt.Dimension(760, Math.min(80 + alunos.size() * 18, 400)));
        JOptionPane.showMessageDialog(null, rolagem, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    private static int converterOpcao(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    private static void aviso(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, TITULO, JOptionPane.INFORMATION_MESSAGE);
    }

    private static void erro(String mensagem) {
        JOptionPane.showMessageDialog(null, mensagem, TITULO, JOptionPane.ERROR_MESSAGE);
    }
}
