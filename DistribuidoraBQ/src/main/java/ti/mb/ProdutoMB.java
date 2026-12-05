
package ti.mb;

import java.io.Serializable;
import java.util.List;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import ti.dao.DAO;
import ti.modelo.Categoria;
import ti.modelo.Produto;

@Named
@SessionScoped
public class ProdutoMB implements Serializable {

    private static final long serialVersionUID = 1L;

    private Produto produto = new Produto();
    private Long categoriaId;

    public void grava() {

        if (categoriaId == null) {
            mensagemErro("Selecione uma categoria.");
            return;
        }

        DAO<Categoria> daoCategoria = new DAO<>(Categoria.class);
        Categoria categoria = daoCategoria.buscaPorId(categoriaId);

        if (categoria == null) {
            mensagemErro("Categoria não encontrada.");
            return;
        }

        // Associa a categoria ao produto.
        produto.setCategoria(categoria);

        DAO<Produto> dao = new DAO<>(Produto.class);

        try {
            if (produto.getId() == null) {

                if (!dao.adiciona(produto)) {
                    mensagemErro("Não foi possível cadastrar o produto.");
                    return;
                }

            } else {
                dao.altera(produto);
            }

            // Limpa o formulário.
            this.produto = new Produto();
            this.categoriaId = null;

        } catch (RuntimeException e) {
            mensagemErro("Não foi possível salvar o produto.");
        }
    }

    public void editar(Produto p) {

        this.produto = p;

        if (p.getCategoria() != null) {
            this.categoriaId = p.getCategoria().getId();
        } else {
            this.categoriaId = null;
        }
    }

    public List<Produto> getProdutos() {
        return new DAO<Produto>(Produto.class).listaTodos();
    }

    public List<Categoria> getCategorias() {
        return new DAO<Categoria>(Categoria.class).listaTodos();
    }

    public void remove(Produto p) {
        DAO<Produto> dao = new DAO<>(Produto.class);
        dao.remove(p);
    }

    public void cancela() {
        this.produto = new Produto();
        this.categoriaId = null;
    }

    private void mensagemErro(String mensagem) {
        FacesContext.getCurrentInstance().addMessage(
            null,
            new FacesMessage(
                FacesMessage.SEVERITY_ERROR,
                mensagem,
                null
            )
        );
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }
}
