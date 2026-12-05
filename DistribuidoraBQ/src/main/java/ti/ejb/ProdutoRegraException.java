
package ti.ejb;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class ProdutoRegraException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public enum Tipo {
        VALIDACAO,
        DUPLICIDADE,
        CONFLITO
    }

    private final Tipo tipo;

    public ProdutoRegraException(String mensagem, Tipo tipo) {
        super(mensagem);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
