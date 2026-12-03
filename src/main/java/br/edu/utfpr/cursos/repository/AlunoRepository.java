package br.edu.utfpr.cursos.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.utfpr.cursos.model.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
