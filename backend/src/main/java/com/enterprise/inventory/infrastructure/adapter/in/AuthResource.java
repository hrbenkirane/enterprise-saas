package com.enterprise.inventory.infrastructure.adapter.in;

import com.enterprise.inventory.application.dto.LoginRequest;
import com.enterprise.inventory.application.dto.LoginResponse;
import com.enterprise.inventory.application.dto.RegisterRequest;
import com.enterprise.inventory.domain.port.in.AuthUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Authentication", description = "User authentication and registration")
public class AuthResource {

    @Inject
    private AuthUseCase authUseCase;

    @POST
    @Path("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @APIResponse(responseCode = "401", description = "Invalid credentials")
    })
    public Response login(LoginRequest request) {
        try {
            LoginResponse response = authUseCase.login(request);
            return Response.ok(response).build();
        } catch (SecurityException e) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @POST
    @Path("/register")
    @Operation(summary = "User registration", description = "Register a new user account")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Registration successful",
                    content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @APIResponse(responseCode = "400", description = "Invalid input or user already exists")
    })
    public Response register(RegisterRequest request) {
        try {
            LoginResponse response = authUseCase.register(request);
            return Response.status(Response.Status.CREATED).entity(response).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}").build();
        }
    }

    @GET
    @Path("/validate")
    @Operation(summary = "Validate JWT token")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Token is valid"),
            @APIResponse(responseCode = "401", description = "Token is invalid or expired")
    })
    public Response validateToken(@QueryParam("token") String token) {
        if (token == null || token.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Token is required\"}").build();
        }
        boolean valid = authUseCase.validateToken(token);
        if (valid) {
            return Response.ok("{\"valid\":true}").build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"valid\":false}").build();
        }
    }
}
