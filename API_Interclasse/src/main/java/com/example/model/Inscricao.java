package com.example.model;

/** Tabela "inscricao". Liga um time a uma modalidade. */
public class Inscricao {

    public static final String PENDENTE = "PENDENTE";
    public static final String CONFIRMADA = "CONFIRMADA";
    public static final String NEGADA = "NEGADA";

    private int id;
    private int timeId;
    private int modalidadeId;
    private String dataInscricao;   // yyyy-MM-dd
    private String status;

    // Campos só de leitura, preenchidos por JOIN no DAO para o frontend não precisar buscar os nomes.
    private String timeNome;
    private String modalidadeNome;

    public Inscricao() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTimeId() { return timeId; }
    public void setTimeId(int timeId) { this.timeId = timeId; }

    public int getModalidadeId() { return modalidadeId; }
    public void setModalidadeId(int modalidadeId) { this.modalidadeId = modalidadeId; }

    public String getDataInscricao() { return dataInscricao; }
    public void setDataInscricao(String dataInscricao) { this.dataInscricao = dataInscricao; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getTimeNome() { return timeNome; }
    public void setTimeNome(String timeNome) { this.timeNome = timeNome; }

    public String getModalidadeNome() { return modalidadeNome; }
    public void setModalidadeNome(String modalidadeNome) { this.modalidadeNome = modalidadeNome; }
}
