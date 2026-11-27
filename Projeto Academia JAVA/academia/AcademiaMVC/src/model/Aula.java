package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Aula {
    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private String nome; // nome do aluno
    private LocalDate data;
    private String horario; // HH:mm
    private String modalidade;
    private Instrutor instrutor;

    public Aula(String nome, LocalDate data, String horario, String modalidade, Instrutor instrutor) {
        this.nome = nome;
        this.data = data;
        this.horario = horario;
        this.modalidade = modalidade;
        this.instrutor = instrutor;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    /** Data no formato DD/MM/AAAA. */
    public String getDataFormatada() { return data != null ? data.format(FORMATO_DATA) : ""; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public String getModalidade() { return modalidade; }
    public void setModalidade(String modalidade) { this.modalidade = modalidade; }

    public Instrutor getInstrutor() { return instrutor; }
    public void setInstrutor(Instrutor instrutor) { this.instrutor = instrutor; }
}
