package core.handlers.users;

import com.google.gson.*;
import core.OperationHandler;
import db.DatabaseHelper;
import models.User;
import utils.JwtUtils;
import utils.responses.ResponseBuilder;
import utils.responses.Responses;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.List;

public class ListUsersHandler implements OperationHandler {
    private final Gson gson = new Gson();

    @Override
    public String handle(JsonObject json) {
        JsonObject response = new JsonObject();

        try {
            DecodedJWT jwt = JwtUtils.validateToken(json);
            String role = jwt.getClaim("role").asString();

            if (role == null || !role.equals("admin")) {
                response.addProperty("status", "401");
                return gson.toJson(response);
            }

            List<User> usuarios = DatabaseHelper.listAllUsers();

            JsonArray usuariosArray = new JsonArray();
            for (User u : usuarios) {
                JsonObject userJson = new JsonObject();
                userJson.addProperty("id", u.getId());
                userJson.addProperty("nome", u.getnome());
                usuariosArray.add(userJson);
            }

            response.addProperty("status", "200");
            response.add("usuarios", usuariosArray);
            return gson.toJson(response);

        } catch (JWTVerificationException e) {
            response.addProperty("status", "401"); 
            return gson.toJson(response);
        } catch (Exception e) {
            return ResponseBuilder.toJson(Responses.INTERNAL_SERVER_ERROR);
        }
    }
}
