package com.example.model;

/** Tabela "partida". Um jogo entre o time A e o time B dentro de uma modalidade. */
public class Partida {

    // Status permitidos
    public static final String AGENDADA = "AGENDADA";
    public static final String EM_ANDAMENTO = "EM_ANDAMENTO";
    public static final String FINALIZADA = "FINALIZADA";
    public static final String CANCELADA = "CANCELADA";

    // Fases permitidas
    public static final String AVULSO = "AVULSO";
    public static final String GRUPOS = "GRUPOS";
    public static final String QUARTAS = "QUARTAS";
    public static final String SEMI = "SEMI";
    public static final String FINAL = "FINAL";

    private int id;
    private int modalidadeId;
    private int timeAId;
    private int timeBId;
    private int placarA;
    private int placarB;
    private String data;     // yyyy-MM-dd
    private String hora;     // HH:mm
    private String local;
    private String fase;
    private String status;

    // Campos só de leitura, preenchidos por JOIN no DAO.
    private String modalidadeNome;
    private String timeANome;
    private String timeBNome;

    public Partida() {
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getModalidadeId() { return modalidadeId; }
    public void setModalidadeId(int modalidadeId) { this.modalidadeId = modalidadeId; }

    public int getTimeAId() { return timeAId; }
    public void setTimeAId(int timeAId) { this.timeAId = timeAId; }

    public int getTimeBId() { return timeBId; }
    public void setTimeBId(int timeBId) { this.timeBId = timeBId; }

    public int getPlacarA() { return placarA; }
    public void setPlacarA(int placarA) { this.placarA = placarA; }

    public int getPlacarB() { return placarB; }
    public void setPlacarB(int placarB) { this.placarB = placarB; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    public String getHora() { return hora; }
    public void setHora(String hora) { this.hora = hora; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public String getFase() { return fase; }
    public void setFase(String fase) { this.fase = fase; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getModalidadeNome() { return modalidadeNome; }
    public void setModalidadeNome(String modalidadeNome) { this.modalidadeNome = modalidadeNome; }

    public String getTimeANome() { return timeANome; }
    public void setTimeANome(String timeANome) { this.timeANome = timeANome; }

    public String getTimeBNome() { return timeBNome; }
    public void setTimeBNome(String timeBNome) { this.timeBNome = timeBNome; }
}
