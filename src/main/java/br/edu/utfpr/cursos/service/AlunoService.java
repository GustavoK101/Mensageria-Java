package br.edu.utfpr.cursos.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.utfpr.cursos.exception.RecursoNaoEncontradoException;
import br.edu.utfpr.cursos.exception.RegraNegocioException;
import br.edu.utfpr.cursos.model.Aluno;
import br.edu.utfpr.cursos.repository.AlunoRepository;
import br.edu.utfpr.cursos.repository.MatriculaRepository;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final MatriculaRepository matriculaRepository;

    public AlunoService(AlunoRepository alunoRepository, MatriculaRepository matriculaRepository) {
        this.alunoRepository = alunoRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @Transactional(readOnly = true)
    public Page<Aluno> listar(Pageable pageable) {
        return alunoRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Aluno buscarPorId(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno", id));
    }

    @Transactional
    public Aluno cadastrar(Aluno aluno) {
        aluno.setId(null);
        if (alunoRepository.existsByEmailIgnoreCase(aluno.getEmail())) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "Já existe um aluno cadastrado com este e-mail");
        }
        return alunoRepository.save(aluno);
    }

    @Transactional
    public Aluno atualizar(Long id, Aluno dados) {
        Aluno aluno = buscarPorId(id);
        if (alunoRepository.existsByEmailIgnoreCaseAndIdNot(dados.getEmail(), id)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT, "Já existe um aluno cadastrado com este e-mail");
        }
        aluno.setNome(dados.getNome());
        aluno.setEmail(dados.getEmail());
        aluno.setIdade(dados.getIdade());
        aluno.setTelefone(dados.getTelefone());
        return alunoRepository.save(aluno);
    }

    @Transactional
    public void remover(Long id) {
        Aluno aluno = buscarPorId(id);
        if (matriculaRepository.existsByAlunoId(id)) {
            throw new RegraNegocioException(HttpStatus.CONFLICT,
                    "Não é possível remover o aluno pois ele possui matrículas vinculadas");
        }
        alunoRepository.delete(aluno);
    }
}
