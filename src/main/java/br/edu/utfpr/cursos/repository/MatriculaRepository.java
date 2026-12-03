package br.edu.utfpr.cursos.repository;

import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.utfpr.cursos.model.Matricula;
import br.edu.utfpr.cursos.model.StatusMatricula;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    boolean existsByCursoId(Long cursoId);

    boolean existsByAlunoId(Long alunoId);

    boolean existsByAlunoIdAndCursoIdAndStatusIn(Long alunoId, Long cursoId, Collection<StatusMatricula> status);
}
