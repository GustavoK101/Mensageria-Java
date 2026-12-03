package br.edu.utfpr.cursos.service;

import java.time.LocalDate;
import java.util.EnumSet;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.utfpr.cursos.dto.MatriculaRequest;
import br.edu.utfpr.cursos.exception.RecursoNaoEncontradoException;
import br.edu.utfpr.cursos.exception.RegraNegocioException;
import br.edu.utfpr.cursos.model.Aluno;
import br.edu.utfpr.cursos.model.Curso;
import br.edu.utfpr.cursos.model.Matricula;
import br.edu.utfpr.cursos.model.StatusMatricula;
import br.edu.utfpr.cursos.repository.MatriculaRepository;

@Service
public class MatriculaService {

    private static final int IDADE_MINIMA = 16;

    private final MatriculaRepository matriculaRepository;
    private final AlunoService alunoService;
    private final CursoService cursoService;

    public MatriculaService(MatriculaRepository matriculaRepository, AlunoService alunoService,
            CursoService cursoService) {
        this.matriculaRepository = matriculaRepository;
        this.alunoService = alunoService;
        this.cursoService = cursoService;
    }

    @Transactional(readOnly = true)
    public Page<Matricula> listar(Pageable pageable) {
        return matriculaRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Matricula buscarPorId(Long id) {
        return matriculaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula", id));
    }

    @Transactional
    public Matricula matricular(MatriculaRequest req) {
        Aluno aluno = alunoService.buscarPorId(req.alunoId());
        Curso curso = cursoService.buscarPorId(req.cursoId());

        if (!Boolean.TRUE.equals(curso.getAtivo())) {
            throw new RegraNegocioException("Não é possível realizar matrícula em um curso inativo");
        }
        if (aluno.getIdade() == null || aluno.getIdade() < IDADE_MINIMA) {
            throw new RegraNegocioException("Não é possível matricular aluno com menos de " + IDADE_MINIMA + " anos");
        }
        if (matriculaRepository.existsByAlunoIdAndCursoIdAndStatusIn(aluno.getId(), curso.getId(),
                EnumSet.of(StatusMatricula.ATIVA, StatusMatricula.TRANCADA))) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "O aluno já possui matrícula em andamento neste curso");
        }

        LocalDate data = req.dataMatricula() != null ? req.dataMatricula() : LocalDate.now();
        StatusMatricula status = req.status() != null ? req.status() : StatusMatricula.ATIVA;
        return matriculaRepository.save(new Matricula(data, status, aluno, curso));
    }

    @Transactional
    public Matricula atualizarStatus(Long id, StatusMatricula novoStatus) {
        Matricula matricula = buscarPorId(id);
        if (matricula.getStatus() == StatusMatricula.CANCELADA && novoStatus != StatusMatricula.CANCELADA) {
            throw new RegraNegocioException("Uma matrícula cancelada não pode ter o status alterado");
        }
        matricula.setStatus(novoStatus);
        return matriculaRepository.save(matricula);
    }

    /** Cancela a matrícula (status CANCELADA), mantendo o histórico. */
    @Transactional
    public Matricula cancelar(Long id) {
        Matricula matricula = buscarPorId(id);
        if (matricula.getStatus() == StatusMatricula.CANCELADA) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "A matrícula já está cancelada");
        }
        matricula.setStatus(StatusMatricula.CANCELADA);
        return matriculaRepository.save(matricula);
    }
}
