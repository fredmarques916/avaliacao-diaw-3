package com.api.config;

import com.api.model.CurriculoSemestre;
import com.api.model.Curso;
import com.api.model.Disciplina;
import com.api.model.Matricula;
import com.api.model.Usuario;
import com.api.model.enums.PerfilUsuario;
import com.api.model.enums.TipoDisciplina;
import com.api.repository.CurriculoSemestreRepository;
import com.api.repository.CursoRepository;
import com.api.repository.DisciplinaRepository;
import com.api.repository.MatriculaRepository;
import com.api.repository.UsuarioRepository;
import com.api.service.CobrancaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoSemestreRepository curriculoRepository;
    private final MatriculaRepository matriculaRepository;
    private final CobrancaService cobrancaService;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      CursoRepository cursoRepository,
                      DisciplinaRepository disciplinaRepository,
                      CurriculoSemestreRepository curriculoRepository,
                      MatriculaRepository matriculaRepository,
                      CobrancaService cobrancaService,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
        this.matriculaRepository = matriculaRepository;
        this.cobrancaService = cobrancaService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            log.info("Banco de dados já possui usuários cadastrados. Seed inicial ignorado.");
            return;
        }

        log.info("Executando seed inicial do Sistema de Matrículas Universitário...");
        String semestreAtual = "2026/2";

        Curso engSw = cursoRepository.save(new Curso("ESW", "Engenharia de Software", 240));
        Curso sisInf = cursoRepository.save(new Curso("SIN", "Sistemas de Informação", 220));

        Usuario secretaria = new Usuario(
                "Secretaria Acadêmica Central",
                "secretaria",
                "secretaria@pucminas.edu.br",
                passwordEncoder.encode("secretaria123"),
                PerfilUsuario.SECRETARIA
        );
        secretaria.setRegistroAcademico("SEC-001");
        usuarioRepository.save(secretaria);

        Usuario profClaudia = criarProfessor(
                "Profa. Dra. Cláudia Fernandes", "prof.claudia", "claudia@pucminas.edu.br",
                "PROF-101", "Ciência da Computação", "Doutora em Engenharia de Software");
        Usuario profMarcos = criarProfessor(
                "Prof. Me. Marcos Oliveira", "prof.marcos", "marcos@pucminas.edu.br",
                "PROF-102", "Sistemas de Informação", "Mestre em Arquitetura Distribuída");

        Usuario alunoLucas = criarAluno(
                "Lucas Mendes", "aluno.lucas", "lucas@pucminas.edu.br", "RA-2026001", engSw.getId());
        Usuario alunoMariana = criarAluno(
                "Mariana Costa", "aluno.mariana", "mariana@pucminas.edu.br", "RA-2026002", engSw.getId());
        Usuario alunoRafael = criarAluno(
                "Rafael Almeida", "aluno.rafael", "rafael@pucminas.edu.br", "RA-2026003", sisInf.getId());
        Usuario alunoBeatriz = criarAluno(
                "Beatriz Nogueira", "aluno.beatriz", "beatriz@pucminas.edu.br", "RA-2026004", engSw.getId());

        Disciplina dDiaw = salvarDisciplina(engSw, "DIAW-401", "Desenvolvimento de Interfaces e Aplicações Web",
                profClaudia.getId(), semestreAtual, TipoDisciplina.OBRIGATORIA, 4, new BigDecimal("420.00"));
        Disciplina dArq = salvarDisciplina(engSw, "ESW-402", "Arquitetura de Software",
                profMarcos.getId(), semestreAtual, TipoDisciplina.OBRIGATORIA, 4, new BigDecimal("410.00"));
        Disciplina dNoSql = salvarDisciplina(engSw, "BDS-403", "Bancos de Dados NoSQL",
                profClaudia.getId(), semestreAtual, TipoDisciplina.OBRIGATORIA, 4, new BigDecimal("390.00"));
        Disciplina dReq = salvarDisciplina(sisInf, "ESW-404", "Engenharia de Requisitos",
                profMarcos.getId(), semestreAtual, TipoDisciplina.OBRIGATORIA, 4, new BigDecimal("380.00"));
        Disciplina dCloud = salvarDisciplina(sisInf, "CLD-405", "Computação em Nuvem e DevOps",
                profMarcos.getId(), semestreAtual, TipoDisciplina.OBRIGATORIA, 4, new BigDecimal("430.00"));

        Disciplina dIa = salvarDisciplina(engSw, "OPT-501", "Inteligência Artificial Aplicada",
                profClaudia.getId(), semestreAtual, TipoDisciplina.OPTATIVA, 2, new BigDecimal("290.00"));
        Disciplina dUx = salvarDisciplina(sisInf, "OPT-502", "Design de Experiência do Usuário (UX)",
                profClaudia.getId(), semestreAtual, TipoDisciplina.OPTATIVA, 2, new BigDecimal("270.00"));
        Disciplina dSeg = salvarDisciplina(engSw, "OPT-503", "Segurança em Aplicações Web",
                profMarcos.getId(), semestreAtual, TipoDisciplina.OPTATIVA, 2, new BigDecimal("310.00"));

        CurriculoSemestre curriculo = new CurriculoSemestre(
                semestreAtual,
                "Oferta Regular de Graduação - 2º Semestre de 2026",
                LocalDate.now().minusDays(2),
                LocalDate.now().plusDays(15)
        );
        List<Disciplina> todas = List.of(dDiaw, dArq, dNoSql, dReq, dCloud, dIa, dUx, dSeg);
        todas.forEach(d -> curriculo.adicionarDisciplina(d.getId()));
        curriculoRepository.save(curriculo);

        // 3 alunos em DIAW-401 (permanecerá ATIVA no encerramento)
        matricularInicial(alunoLucas, dDiaw, semestreAtual);
        matricularInicial(alunoMariana, dDiaw, semestreAtual);
        matricularInicial(alunoRafael, dDiaw, semestreAtual);

        // 3 alunos em ESW-402 (permanecerá ATIVA no encerramento)
        matricularInicial(alunoMariana, dArq, semestreAtual);
        matricularInicial(alunoRafael, dArq, semestreAtual);
        matricularInicial(alunoBeatriz, dArq, semestreAtual);

        // Apenas 1 aluno em OPT-501 (será CANCELADA se encerrar com < 3)
        matricularInicial(alunoBeatriz, dIa, semestreAtual);

        log.info("Seed inicial concluído com sucesso (semestre ativo: {}).", semestreAtual);
    }

    private Usuario criarProfessor(String nome, String username, String email,
                                   String registro, String departamento, String titulacao) {
        Usuario u = new Usuario(nome, username, email, passwordEncoder.encode("professor123"), PerfilUsuario.PROFESSOR);
        u.setRegistroAcademico(registro);
        u.setDepartamento(departamento);
        u.setTitulacao(titulacao);
        return usuarioRepository.save(u);
    }

    private Usuario criarAluno(String nome, String username, String email, String registro, String cursoId) {
        Usuario u = new Usuario(nome, username, email, passwordEncoder.encode("aluno123"), PerfilUsuario.ALUNO);
        u.setRegistroAcademico(registro);
        u.setCursoId(cursoId);
        return usuarioRepository.save(u);
    }

    private Disciplina salvarDisciplina(Curso curso, String codigo, String nome, String professorId,
                                        String semestre, TipoDisciplina tipo, int creditos, BigDecimal valor) {
        Disciplina d = disciplinaRepository.save(
                new Disciplina(codigo, nome, curso.getId(), professorId, semestre, tipo, creditos, valor));
        curso.adicionarDisciplina(d.getId());
        cursoRepository.save(curso);
        return d;
    }

    private void matricularInicial(Usuario aluno, Disciplina disciplina, String semestre) {
        matriculaRepository.save(new Matricula(aluno.getId(), disciplina.getId(), semestre, disciplina.getTipo()));
        cobrancaService.notificarSistemaCobrancas(
                aluno,
                semestre,
                "MATRICULA_EFETIVADA",
                "Matrícula inicial registrada na disciplina " + disciplina.getCodigo() + " - " + disciplina.getNome() + "."
        );
    }
}
