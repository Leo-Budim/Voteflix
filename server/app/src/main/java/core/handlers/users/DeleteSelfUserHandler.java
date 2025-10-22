package core.handlers.users;

import com.google.gson.*;
import core.OperationHandler;
import db.DatabaseHelper;
import utils.JwtUtils;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

public class DeleteSelfUserHandler implements OperationHandler {
    private final Gson gson = new Gson();
    @Override
    public String handle(JsonObject json) {
        JsonObject response = new JsonObject();

        try {
            DecodedJWT jwt = JwtUtils.validateToken(json);
            String token = json.get("token").getAsString();

            String userId = jwt.getClaim("id").asString();

            boolean deleted = DatabaseHelper.deleteUserById(Integer.parseInt(userId));
            DatabaseHelper.invalidarToken(token);
            if (deleted) {
                response.addProperty("status", "200");
            } else {
                response.addProperty("status", "404");
            }

            return gson.toJson(response);

        } catch (JWTVerificationException e) {
            response.addProperty("status", "401");
            return gson.toJson(response);
        } catch (Exception e) {
            response.addProperty("status", "500");
            response.addProperty("erro", e.getMessage());
            return gson.toJson(response);
        }
    }
}
