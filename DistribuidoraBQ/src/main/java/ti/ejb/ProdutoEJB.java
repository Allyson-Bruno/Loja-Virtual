
package ti.ejb;

import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ti.dto.ProdutoEntradaDTO;
import ti.ejb.ProdutoRegraException.Tipo;
import ti.modelo.Categoria;
import ti.modelo.Produto;

@Stateless
public class ProdutoEJB {

    @PersistenceContext(unitName = "lojavirtualEJB")
    private EntityManager em;

    // Lista todos os produtos.
    public List<Produto> listar() {

        String jpql =
            "SELECT p FROM Produto p " +
            "JOIN FETCH p.categoria " +
            "ORDER BY p.id";

        return em.createQuery(jpql, Produto.class)
                 .getResultList();
    }

    // Busca um produto pelo ID.
    public Produto buscarPorId(Long id) {

        return em.find(Produto.class, id);
    }

    // Lista produtos de uma categoria.
    public List<Produto> listarPorCategoria(Long categoriaId) {

        String jpql =
            "SELECT p FROM Produto p " +
            "JOIN FETCH p.categoria " +
            "WHERE p.categoria.id = :categoriaId";

        return em.createQuery(jpql, Produto.class)
                 .setParameter("categoriaId", categoriaId)
                 .getResultList();
    }

    // Busca um produto pelo código/SKU.
    public Produto buscarPorCodigo(String codigo) {

        String jpql =
            "SELECT p FROM Produto p " +
            "WHERE p.codigo = :codigo";

        return em.createQuery(jpql, Produto.class)
                 .setParameter("codigo", codigo)
                 .getResultStream()
                 .findFirst()
                 .orElse(null);
    }
    

public Produto cadastrar(ProdutoEntradaDTO dados) {

    if (dados == null) {
        throw new ProdutoRegraException(
            "Informe os dados do produto.",
            Tipo.VALIDACAO
        );
    }

    String codigo = dados.getCodigo() == null ? "" : dados.getCodigo().trim();

    String nome = dados.getNome() == null ? "" : dados.getNome().trim();

    // Validação do código
    if (codigo.isBlank() || codigo.length() > 50) {
        throw new ProdutoRegraException(
            "Informe um código válido de até 50 caracteres.",
            Tipo.VALIDACAO
        );
    }

    // Validação do nome
    if (nome.isBlank() || nome.length() > 255) {
        throw new ProdutoRegraException(
            "Informe um nome válido.",
            Tipo.VALIDACAO
        );
    }

    // Validação do preço
    if (dados.getPreco() == null || !Double.isFinite(dados.getPreco())
            || dados.getPreco() < 0) {

        throw new ProdutoRegraException(
            "O preço deve ser um número não negativo.",
            Tipo.VALIDACAO
        );
    }

    // Validação do estoque
    if (dados.getQuantidadeEstoque() == null
            || dados.getQuantidadeEstoque() < 0) {

        throw new ProdutoRegraException(
            "O estoque não pode ser negativo.",
            Tipo.VALIDACAO
        );
    }

    // Validação da descrição
    if (dados.getDescricao() != null
            && dados.getDescricao().length() > 255) {

        throw new ProdutoRegraException(
            "A descrição não pode ultrapassar 255 caracteres.",
            Tipo.VALIDACAO
        );
    }

    // Verifica se o código já existe
    if (buscarPorCodigo(codigo) != null) {
        throw new ProdutoRegraException(
            "Já existe um produto com esse código.",
            Tipo.DUPLICIDADE
        );
    }

    // Verifica a categoria
    Categoria categoria = null;

    if (dados.getCategoriaId() != null) {
        categoria = em.find(
            Categoria.class,
            dados.getCategoriaId()
        );
    }

    if (categoria == null) {
        throw new ProdutoRegraException(
            "Categoria inválida ou inexistente.",
            Tipo.VALIDACAO
        );
    }

    // Cria a entidade
    Produto produto = new Produto();

    produto.setCodigo(codigo);
    produto.setNome(nome);
    produto.setDescricao(dados.getDescricao());
    produto.setPreco(dados.getPreco());
    produto.setQuantidadeEstoque(dados.getQuantidadeEstoque());
    produto.setCategoria(categoria);

    // Persiste usando JPA
    em.persist(produto);
    em.flush();

    return produto;
}


public Produto atualizar(Long id, ProdutoEntradaDTO dados) {

    // 1. Verifica se o produto existe.
    Produto produto = em.find(Produto.class, id);

    if (produto == null) {
        return null;
    }

    // 2. Verifica se o JSON foi informado.
    if (dados == null) {
        throw new ProdutoRegraException(
            "Informe os dados do produto.",
            Tipo.VALIDACAO
        );
    }

    String codigo = dados.getCodigo() == null
            ? ""
            : dados.getCodigo().trim();

    String nome = dados.getNome() == null
            ? ""
            : dados.getNome().trim();

    // 3. Validação do código.
    if (codigo.isBlank() || codigo.length() > 50) {
        throw new ProdutoRegraException(
            "Informe um código válido de até 50 caracteres.",
            Tipo.VALIDACAO
        );
    }

    // 4. Validação do nome.
    if (nome.isBlank() || nome.length() > 255) {
        throw new ProdutoRegraException(
            "Informe um nome válido.",
            Tipo.VALIDACAO
        );
    }

    // 5. Validação da descrição.
    if (dados.getDescricao() != null
            && dados.getDescricao().length() > 255) {

        throw new ProdutoRegraException(
            "A descrição não pode ultrapassar 255 caracteres.",
            Tipo.VALIDACAO
        );
    }

    // 6. Validação do preço.
    if (dados.getPreco() == null
            || !Double.isFinite(dados.getPreco())
            || dados.getPreco() < 0) {

        throw new ProdutoRegraException(
            "O preço deve ser um número não negativo.",
            Tipo.VALIDACAO
        );
    }

    // 7. Validação do estoque.
    if (dados.getQuantidadeEstoque() == null
            || dados.getQuantidadeEstoque() < 0) {

        throw new ProdutoRegraException(
            "O estoque não pode ser negativo.",
            Tipo.VALIDACAO
        );
    }

    // 8. Verifica se o código pertence a outro produto.
    Produto outroProduto = buscarPorCodigo(codigo);

    if (outroProduto != null
            && !outroProduto.getId().equals(id)) {

        throw new ProdutoRegraException(
            "Já existe outro produto com esse código.",
            Tipo.DUPLICIDADE
        );
    }

    // 9. Busca a categoria informada.
    Categoria categoria = null;

    if (dados.getCategoriaId() != null) {
        categoria = em.find(
            Categoria.class,
            dados.getCategoriaId()
        );
    }

    if (categoria == null) {
        throw new ProdutoRegraException(
            "Categoria inválida ou inexistente.",
            Tipo.VALIDACAO
        );
    }

    // 10. Atualiza os atributos do produto.
    produto.setCodigo(codigo);
    produto.setNome(nome);
    produto.setDescricao(dados.getDescricao());
    produto.setPreco(dados.getPreco());
    produto.setQuantidadeEstoque(dados.getQuantidadeEstoque());
    produto.setCategoria(categoria);

    // 11. Sincroniza as alterações com o banco.
    em.flush();

    return produto;
}


public boolean excluir(Long id) {

    // 1. Busca o produto.
    Produto produto = em.find(Produto.class, id);

    if (produto == null) {
        return false;
    }

    // 2. Verifica se o produto está em alguma nota fiscal.
    Long quantidade = em.createQuery(
        "SELECT COUNT(i) FROM ItemNota i " +
        "WHERE i.produto.id = :produtoId",
        Long.class
    )
    .setParameter("produtoId", id)
    .getSingleResult();

    // 3. Impede exclusão de produto associado.
    if (quantidade > 0) {

        throw new ProdutoRegraException(
            "Não é possível excluir um produto " +
            "associado a uma nota fiscal.",
            Tipo.CONFLITO
        );
    }

    // 4. Remove o produto.
    em.remove(produto);

    // 5. Sincroniza a exclusão com o banco.
    em.flush();

    return true;
}

    
}
