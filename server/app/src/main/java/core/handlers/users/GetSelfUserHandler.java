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

public class GetSelfUserHandler implements OperationHandler {
    private final Gson gson = new Gson();

    @Override
    public String handle(JsonObject json) {
        JsonObject response = new JsonObject();

        try {
            DecodedJWT jwt = JwtUtils.validateToken(json);

            String userId = jwt.getClaim("id").asString();

            User u = DatabaseHelper.getUserById(Integer.parseInt(userId));
            if (u == null) {
                return ResponseBuilder.toJson(Responses.NOT_FOUND);
            }

            response.addProperty("status", "200");
            response.addProperty("usuario", u.getnome());
            return gson.toJson(response);

        } catch (JWTVerificationException e) {
            response.addProperty("status", "401");
            return gson.toJson(response);
        } catch (Exception e) {
            return ResponseBuilder.toJson(Responses.INTERNAL_SERVER_ERROR);
        }
    }
}
