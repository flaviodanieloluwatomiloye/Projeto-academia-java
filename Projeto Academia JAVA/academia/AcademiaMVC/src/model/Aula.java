package model;

public class Aula {
    private int id;
    private String nome;
    private String diaSemana;
    private String horario; // HH:mm
    private int vagas;
    private Instrutor instrutor;

    public Aula(String nome, String diaSemana, String horario, int vagas, Instrutor instrutor) {
        this.nome = nome;
        this.diaSemana = diaSemana;
        this.horario = horario;
        this.vagas = vagas;
        this.instrutor = instrutor;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public int getVagas() { return vagas; }
    public void setVagas(int vagas) { this.vagas = vagas; }

    public Instrutor getInstrutor() { return instrutor; }
    public void setInstrutor(Instrutor instrutor) { this.instrutor = instrutor; }
}
