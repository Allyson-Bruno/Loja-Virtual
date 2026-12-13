package ti.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Produto {
	@Id
	@SequenceGenerator(name = "produto_gen", sequenceName = "produto_seq", allocationSize = 1)
	@GeneratedValue(generator = "produto_gen", strategy = GenerationType.SEQUENCE)
	private Long id;
	@NotBlank(message = "Campo Nome não pode ser vazio")
	private String nome;
	private String descricao;
	private Double preco;
	
	@Column(name = "codigo", nullable = false, unique = true, length = 50)
	private String codigo;

	@Column(name = "quantidade_estoque", nullable = false)
	@Min(value = 0, message = "O estoque não pode ser negativo.")
	private Integer quantidadeEstoque = 0;

	@ManyToOne(optional = false)
	@JoinColumn(name = "categoria_id", nullable = false)
	@NotNull(message = "A categoria é obrigatória.")
	private Categoria categoria;
	
	public Long getId() {
		return id;
	}
	
	public void setId(Long id) {
		this.id = id;
	}
	
	public String getNome() {
		return nome;
	}
	
	public void setNome(String nome) {
		this.nome = nome;
	}
	
	public String getDescricao() {
		return descricao;
	}
	
	public void setDescricao(String descricao) {
		this.descricao = descricao;
	}
	
	public Double getPreco() {
		return preco;
	}
	
	public void setPreco(Double preco) {
		this.preco = preco;
	}
	
	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public Integer getQuantidadeEstoque() {
		return quantidadeEstoque;
	}

	public void setQuantidadeEstoque(Integer quantidadeEstoque) {
		this.quantidadeEstoque = quantidadeEstoque;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public void setCategoria(Categoria categoria) {
		this.categoria = categoria;
	}

	@Override
	public String toString() {
		return String.format("Produto [id=%s, nome=%s, descricao=%s, preco=%s]", id, nome, descricao, preco);
	}		
}
