package core.handlers.authentication;
import com.google.gson.*;
import core.OperationHandler;
import db.DatabaseHelper;
import models.User;
import utils.JwtConstants;
import utils.responses.ResponseBuilder;
import utils.responses.Responses;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import java.util.Date;

public class LoginHandler implements OperationHandler {
    private final Gson gson = new Gson();

    @Override
    public String handle(JsonObject json) {
        try {
            String nome = json.get("usuario").getAsString();
            String senha = json.get("senha").getAsString();

            User u = DatabaseHelper.getUserByName(nome);
            JsonObject response = new JsonObject();

            if (u != null && u.getsenha().equals(senha)) {
                Algorithm algorithm = Algorithm.HMAC256(JwtConstants.SECRET);
                String token = JWT.create()
                        .withClaim("id", u.getId())
                        .withClaim("nome", u.getnome())
                        .withClaim("role", u.getIsAdmin() ? "admin" : "user")
                        .withExpiresAt(new Date(System.currentTimeMillis() + 3600_000))
                        .sign(algorithm);

                response.addProperty("status", "200");
                response.addProperty("token", token);
            } else if (u == null) {
                return ResponseBuilder.toJson(Responses.UNPROCESSABLE_ENTITY);
            } else {
                return ResponseBuilder.toJson(Responses.UNPROCESSABLE_ENTITY);
                
            }

            return gson.toJson(response);

        } catch (Exception e) {
            return ResponseBuilder.toJson(Responses.INTERNAL_SERVER_ERROR);
        }
    }
}
