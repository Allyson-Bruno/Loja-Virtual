
package ti.dto;

import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "lote")
@XmlAccessorType(XmlAccessType.FIELD)
public class LoteImportacaoDTO {

    @XmlElementWrapper(name = "produtos")
    @XmlElement(name = "produto")
    private List<ProdutoImportacaoDTO> produtos;

    public List<ProdutoImportacaoDTO> getProdutos() {
        return produtos;
    }

    public void setProdutos(List<ProdutoImportacaoDTO> produtos) {
        this.produtos = produtos;
    }
    
}//class LoteImportacaoDTO.
