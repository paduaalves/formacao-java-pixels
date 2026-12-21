package br.com.padua.exception;

/*
 * Lançada quando buscamos por id e ele não existe no repositório.
 * Em vez de devolver null (bomba-relógio da aula de exceções),
 * avisamos com uma exceção da nossa hierarquia.
 */
public class RecursoNaoEncontradoException extends RegraDeNegocioException {

    private final String recurso;
    private final Integer id;

    public RecursoNaoEncontradoException(String recurso, Integer id) {
        super(recurso + " não encontrado(a) com id " + id + ".");
        this.recurso = recurso;
        this.id = id;
    }

    public String getRecurso() {
        return recurso;
    }

    public Integer getId() {
        return id;
    }
}
