
package ti.rest;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import ti.dto.LoteImportacaoDTO;
import ti.dto.ProdutoEntradaDTO;
import ti.ejb.ProdutoEJB;
import ti.ejb.ProdutoRegraException;
import ti.modelo.Produto;

@Path("/produtos")
@Produces(MediaType.APPLICATION_JSON)
public class ProdutoResource {

    @EJB
    private ProdutoEJB produtoEJB;

    // GET /api/produtos
    // GET /api/produtos?categoria=4
    @GET
    public List<Produto> listar(
            @QueryParam("categoria") Long categoriaId) {

        if (categoriaId != null) {
            return produtoEJB.listarPorCategoria(categoriaId);
        }

        return produtoEJB.listar();
    }

    // GET /api/produtos/15
    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {

        Produto produto = produtoEJB.buscarPorId(id);

        if (produto == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of(
                        "erro", "Produto não encontrado."
                    ))
                    .build();
        }

        return Response.ok(produto).build();
    }
    

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response cadastrar( ProdutoEntradaDTO dados, @Context UriInfo uriInfo) {

    try {

        Produto produto = produtoEJB.cadastrar(dados);

        URI localizacao = uriInfo
                .getAbsolutePathBuilder()
                .path(produto.getId().toString())
                .build();

        return Response.created(localizacao)
                .entity(produto)
                .build();

    } catch (ProdutoRegraException e) {

        int status = e.getTipo()
                == ProdutoRegraException.Tipo.DUPLICIDADE
                ? 409
                : 400;

        return Response.status(status)
                .entity(Map.of("erro", e.getMessage()))
                .build();
    	}
	}


	@PUT
	@Path("/{id}")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response atualizar(
	        @PathParam("id") Long id,
	        ProdutoEntradaDTO dados) {
	
	    try {
	
	        Produto produto = produtoEJB.atualizar(id, dados);
	
	        // Produto não encontrado.
	        if (produto == null) {
	            return Response.status(
	                    Response.Status.NOT_FOUND)
	                    .entity(Map.of(
	                        "erro", "Produto não encontrado."
	                    ))
	                    .build();
	        }
	
	        // Produto atualizado com sucesso.
	        return Response.ok(produto).build();
	
	    } catch (ProdutoRegraException e) {
	
	        int status = e.getTipo()
	                == ProdutoRegraException.Tipo.DUPLICIDADE
	                ? 409
	                : 400;
	
	        return Response.status(status)
	                .entity(Map.of("erro", e.getMessage()))
	                .build();
	    }
	}

	
	@DELETE
	@Path("/{id}")
	public Response excluir(@PathParam("id") Long id) {
	
	    try {
	
	        boolean excluido = produtoEJB.excluir(id);
	
	        // Produto inexistente.
	        if (!excluido) {
	            return Response.status(
	                    Response.Status.NOT_FOUND)
	                    .entity(Map.of(
	                        "erro", "Produto não encontrado."
	                    ))
	                    .build();
	        }
	
	        // Exclusão realizada.
	        return Response.noContent().build();
	
	    } catch (ProdutoRegraException e) {
	
	        return Response.status(
	                Response.Status.CONFLICT)
	                .entity(Map.of(
	                    "erro", e.getMessage()
	                ))
	                .build();
	    }
	}


	@POST
	@Path("/importacao")
	@Consumes(MediaType.APPLICATION_JSON)
	public Response importarJson(LoteImportacaoDTO lote) {
	
	    try {
	
	        Map<String, Integer> resultado = produtoEJB.importar(lote);
	
	        return Response.ok(resultado).build();
	
	    } catch (ProdutoRegraException e) {
	
	        return Response.status(Response.Status.BAD_REQUEST)
	                .entity(Map.of(
	                    "erro", e.getMessage()
	                ))
	                .build();
	    }
	}

}//class ProdutoResource.
