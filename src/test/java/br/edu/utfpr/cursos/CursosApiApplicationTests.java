package br.edu.utfpr.cursos;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CursosApiApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void listaCursosComPaginacaoEOrdenacao() throws Exception {
        mvc.perform(get("/cursos").param("page", "0").param("size", "2").param("sort", "nome,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()", is(2)))
                .andExpect(jsonPath("$.content[0].nome", is("Banco de Dados Relacional")))
                .andExpect(jsonPath("$.page.totalElements", is(5)));
    }

    @Test
    void cadastroDeCursoInvalidoRetornaMensagensDeValidacao() throws Exception {
        mvc.perform(post("/cursos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"abc\",\"cargaHoraria\":0,\"categoria\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.cargaHoraria").exists())
                .andExpect(jsonPath("$.campos.categoria").exists())
                .andExpect(jsonPath("$.campos.ativo").exists());
    }

    @Test
    void crudDeAluno() throws Exception {
        mvc.perform(post("/alunos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Eva Castro\",\"email\":\"eva@email.com\",\"idade\":20}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(5)));

        mvc.perform(put("/alunos/5").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Eva Castro Silva\",\"email\":\"eva@email.com\",\"idade\":21}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idade", is(21)));

        mvc.perform(delete("/alunos/5")).andExpect(status().isNoContent());
        mvc.perform(get("/alunos/5")).andExpect(status().isNotFound());
    }

    @Test
    void alunoMenorDe16NaoPodeSerCadastrado() throws Exception {
        mvc.perform(post("/alunos").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Joao\",\"email\":\"joao@email.com\",\"idade\":15}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.idade").exists());
    }

    @Test
    void naoPermiteMatriculaEmCursoInativo() throws Exception {
        mvc.perform(post("/matriculas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alunoId\":2,\"cursoId\":4}"))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void realizaAtualizaECancelaMatricula() throws Exception {
        mvc.perform(post("/matriculas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"alunoId\":4,\"cursoId\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("ATIVA")))
                .andExpect(jsonPath("$.aluno.id", is(4)))
                .andExpect(jsonPath("$.curso.id", is(5)));

        mvc.perform(put("/matriculas/5").contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"TRANCADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("TRANCADA")));

        mvc.perform(delete("/matriculas/5")).andExpect(status().isNoContent());
        mvc.perform(get("/matriculas/5")).andExpect(jsonPath("$.status", is("CANCELADA")));
    }

    @Test
    void naoPermiteExcluirCursoOuAlunoComMatriculas() throws Exception {
        mvc.perform(delete("/cursos/1")).andExpect(status().isConflict());
        mvc.perform(delete("/alunos/1")).andExpect(status().isConflict());
    }
}
