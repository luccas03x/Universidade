package com.mycompany.universidade;

import java.math.BigDecimal;

/**
 * Um aluno da universidade, do jeito que ele está guardado na tabela "aluno".
 */
public class Aluno {

    private int idAluno;
    private String nome;
    private long ra;
    private String telefone;
    private String naturalidade;
    private BigDecimal nota;

    public Aluno() {
    }

    public Aluno(String nome, long ra, String telefone, String naturalidade, BigDecimal nota) {
        this.nome = nome;
        this.ra = ra;
        this.telefone = telefone;
        this.naturalidade = naturalidade;
        this.nota = nota;
    }

    public int getIdAluno() {
        return idAluno;
    }

    public void setIdAluno(int idAluno) {
        this.idAluno = idAluno;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public long getRa() {
        return ra;
    }

    public void setRa(long ra) {
        this.ra = ra;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getNaturalidade() {
        return naturalidade;
    }

    public void setNaturalidade(String naturalidade) {
        this.naturalidade = naturalidade;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public void setNota(BigDecimal nota) {
        this.nota = nota;
    }

    @Override
    public String toString() {
        return String.format("%-4d %-22s %-12d %-16s %-20s %5s",
                idAluno, nome, ra,
                telefone == null ? "" : telefone,
                naturalidade == null ? "" : naturalidade,
                nota == null ? "-" : nota.toPlainString());
    }
}
