package br.edu.utfpr.cursos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.utfpr.cursos.model.Curso;

public interface CursoRepository extends JpaRepository<Curso, Long> {
}
