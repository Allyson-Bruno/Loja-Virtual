
package ti.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Essa classe habilita o JAX-RS na aplicação e define /api como caminho-base para nossos endpoints.
 */

@ApplicationPath("/api")
public class RestApplication extends Application {

}
