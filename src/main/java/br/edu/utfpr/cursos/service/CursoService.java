package br.edu.utfpr.cursos.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.utfpr.cursos.exception.RecursoNaoEncontradoException;
import br.edu.utfpr.cursos.exception.RegraNegocioException;
import br.edu.utfpr.cursos.model.Curso;
import br.edu.utfpr.cursos.repository.CursoRepository;
import br.edu.utfpr.cursos.repository.MatriculaRepository;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;

    public CursoService(CursoRepository cursoRepository, MatriculaRepository matriculaRepository) {
        this.cursoRepository = cursoRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @Transactional(readOnly = true)
    public Page<Curso> listar(Pageable pageable) {
        return cursoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Curso buscarPorId(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso", id));
    }

    @Transactional
    public Curso cadastrar(Curso curso) {
        curso.setId(null);
        return cursoRepository.save(curso);
    }

    @Transactional
    public Curso atualizar(Long id, Curso dados) {
        Curso curso = buscarPorId(id);
        curso.setNome(dados.getNome());
        curso.setCargaHoraria(dados.getCargaHoraria());
        curso.setCategoria(dados.getCategoria());
        curso.setAtivo(dados.getAtivo());
        return cursoRepository.save(curso);
    }

    @Transactional
    public void remover(Long id) {
        Curso curso = buscarPorId(id);
        if (matriculaRepository.existsByCursoId(id)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT,
                    "Não é possível remover o curso pois ele possui matrículas vinculadas");
        }
        cursoRepository.delete(curso);
    }
}
