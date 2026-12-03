package br.edu.utfpr.cursos.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@JsonPropertyOrder({"id"})
@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do curso é obrigatório")
    @Size(min = 5, max = 120, message = "O nome do curso deve ter entre 5 e 120 caracteres")
    @Column(nullable = false, length = 120)
    private String nome;

    @NotNull(message = "A carga horária é obrigatória")
    @Positive(message = "A carga horária deve ser maior que 0")
    @Column(nullable = false)
    private Integer cargaHoraria;

    @NotBlank(message = "A categoria é obrigatória")
    @Size(max = 60, message = "A categoria deve ter no máximo 60 caracteres")
    @Column(nullable = false, length = 60)
    private String categoria;

    @NotNull(message = "O campo ativo é obrigatório")
    @Column(nullable = false)
    private Boolean ativo;

    @JsonIgnore
    @OneToMany(mappedBy = "curso")
    private List<Matricula> matriculas = new ArrayList<>();

    public Curso() {
    }

    public Curso(String nome, Integer cargaHoraria, String categoria, Boolean ativo) {
        this.nome = nome;
        this.cargaHoraria = cargaHoraria;
        this.categoria = categoria;
        this.ativo = ativo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(Integer cargaHoraria) { this.cargaHoraria = cargaHoraria; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public List<Matricula> getMatriculas() { return matriculas; }
    public void setMatriculas(List<Matricula> matriculas) { this.matriculas = matriculas; }
}
