package core.handlers.users;

import com.google.gson.*;
import core.OperationHandler;
import db.DatabaseHelper;
import utils.JwtUtils;
import utils.responses.ResponseBuilder;
import utils.responses.Responses;
import com.auth0.jwt.interfaces.DecodedJWT;

public class UpdateSelfUserHandler implements OperationHandler {
    private final Gson gson = new Gson();

    @Override
    public String handle(JsonObject json) {
        JsonObject response = new JsonObject();

        try {
            DecodedJWT jwt = JwtUtils.validateToken(json);
            JsonObject userJson = json.getAsJsonObject("usuario");

            String userId = jwt.getClaim("id").asString();

            if (!userJson.has("senha")) {
                return ResponseBuilder.toJson(Responses.UNPROCESSABLE_ENTITY);
            }

            String novaSenha = userJson.get("senha").getAsString();

            if (novaSenha.length() < 3 || novaSenha.length() > 20) {
                return ResponseBuilder.toJson(Responses.INVALID_INPUT);
            }

            boolean sucesso = DatabaseHelper.updateUserPassword(Integer.parseInt(userId), novaSenha);
            if (sucesso) {
                response.addProperty("status", "200");
                return gson.toJson(response);
            } else {
                return ResponseBuilder.toJson(Responses.NOT_FOUND);
            } 

        } catch (Exception e) {
            return ResponseBuilder.toJson(Responses.INTERNAL_SERVER_ERROR);
        }
    }
}
