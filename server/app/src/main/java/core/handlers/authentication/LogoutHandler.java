package core.handlers.authentication;

import com.google.gson.JsonObject;
import com.google.gson.Gson;
import core.OperationHandler;
import db.DatabaseHelper;
import utils.JwtUtils;
import utils.responses.ResponseBuilder;
import utils.responses.Responses;
import com.auth0.jwt.interfaces.DecodedJWT;

public class LogoutHandler implements OperationHandler {
    private final Gson gson = new Gson();

    @Override
    public String handle(JsonObject json) {
        JsonObject response = new JsonObject();

        try {
            DecodedJWT jwt = JwtUtils.validateToken(json);
            String token = json.get("token").getAsString();

            DatabaseHelper.invalidarToken(token);

            response.addProperty("status", "200");
            response.addProperty("mensagem", "Sucesso: Operação realizada com sucesso");
            return gson.toJson(response);

        } catch (Exception e) {
            return ResponseBuilder.toJson(Responses.INTERNAL_SERVER_ERROR);
        }
    }
}
