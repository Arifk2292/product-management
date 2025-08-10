package com.product.resource;

import java.util.List;

import org.jboss.logging.Logger;

import com.product.dto.ProductDTO;
import com.product.entity.Product;
import com.product.model.StockResponse;

import io.quarkus.hibernate.reactive.panache.Panache;
import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class ProductResource {

    private static final Logger LOGGER = Logger.getLogger(ProductResource.class);

    // Create a new product
    @POST
    @WithSession
    public Uni<Response> createProduct(@Valid ProductDTO productDTO) {
        LOGGER.info("Creating new product: " + productDTO.getName());
        Product product = new Product();
        product.setName(productDTO.getName());
        product.setDescription(productDTO.getDescription());
        product.setPrice(productDTO.getPrice());
        product.setQuantity(productDTO.getQuantity());

        return Panache.withTransaction(product::persist)
                .map(p -> {
                    productDTO.setId(((Product) p).getId());
                    return Response.status(Response.Status.CREATED).entity(productDTO).build();
                });
    }

    // Read all products
    @GET
    @WithSession
    public Uni<List<Product>> getAllProducts() {
        LOGGER.info("Retrieving all products");
        return Product.listAll();
    }

    // Read a specific product by ID
    @GET
    @Path("/{id}")
    @WithSession
    public Uni<Response> getProductById(@PathParam("id") Integer id) {
        LOGGER.info("Retrieving product with ID: " + id);
        return Product.<Product>findById(id)
                .onItem().ifNotNull().transform(product -> Response.ok(product).build())
                .onItem().ifNull().continueWith(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    // Update a product by ID
    @PUT
    @Path("/{id}")
    @WithSession
    public Uni<Response> updateProduct(@PathParam("id") Integer id, @Valid ProductDTO productDTO) {
        LOGGER.info("Updating product with ID: " + id);
        return Panache.withTransaction(() ->
                Product.<Product>findById(id)
                        .onItem().ifNotNull().transformToUni(product -> {
                            product.setName(productDTO.getName());
                            product.setDescription(productDTO.getDescription());
                            product.setPrice(productDTO.getPrice());
                            product.setQuantity(productDTO.getQuantity());
                            return product.persist().map(p -> Response.ok(productDTO).build());
                        })
                        .onItem().ifNull().continueWith(() -> Response.status(Response.Status.NOT_FOUND).build())
        );
    }

    // Delete a product by ID
    @DELETE
    @Path("/{id}")
    @WithSession
    public Uni<Response> deleteProduct(@PathParam("id") Integer id) {
        LOGGER.info("Deleting product with ID: " + id);
        return Panache.withTransaction(() ->
                Product.deleteById(id)
                        .map(deleted -> deleted
                                ? Response.noContent().build()
                                : Response.status(Response.Status.NOT_FOUND).build())
        );
    }

    // Check stock availability
    @GET
    @Path("/{id}/stock")
    @WithSession
    public Uni<Response> checkStock(@PathParam("id") Integer id, @QueryParam("count") @DefaultValue("1") Integer count) {
        LOGGER.info("Checking stock for product ID: " + id + ", count: " + count);
        if (count < 0) {
            return Uni.createFrom().item(Response.status(Response.Status.BAD_REQUEST)
                    .entity("Count must be non-negative").build());
        }
        return Product.<Product>findById(id)
                .onItem().ifNotNull().transform(product -> {
                    boolean available = product.getQuantity() >= count;
                    return Response.ok(new StockResponse(available, product.getQuantity())).build();
                })
                .onItem().ifNull().continueWith(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    // Get all products sorted by price
    @GET
    @Path("/sortedByPrice")
    @WithSession
    public Uni<List<Product>> getProductsSortedByPrice() {
        LOGGER.info("Retrieving all products sorted by price");
        return Product.find("order by price asc").list();
    }

}