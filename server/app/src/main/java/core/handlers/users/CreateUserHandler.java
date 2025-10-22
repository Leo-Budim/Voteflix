package core.handlers.users;

import core.OperationHandler;
import com.google.gson.*;
import models.User;
import utils.responses.ResponseBuilder;
import utils.responses.Responses;
import db.DatabaseHelper;

public class CreateUserHandler implements OperationHandler {
    private final Gson gson = new Gson();

    @Override
    public String handle(JsonObject json) {
        try {
            JsonObject userJson = json.getAsJsonObject("usuario");
            User u = gson.fromJson(userJson, User.class);

            if (u.getnome() == null || u.getsenha() == null) {
            return ResponseBuilder.toJson(Responses.UNPROCESSABLE_ENTITY);
        }

        if (u.getnome().length() < 3 || u.getnome().length() > 20) {
            return ResponseBuilder.toJson(Responses.INVALID_INPUT);
        }

        if (u.getsenha().length() < 3 || u.getsenha().length() > 20) {
            return ResponseBuilder.toJson(Responses.INVALID_INPUT);
        }

        boolean saved = DatabaseHelper.saveUser(u);
        if (!saved) {
            return ResponseBuilder.toJson(Responses.ALREADY_EXISTIS);
        }
        return ResponseBuilder.toJson(Responses.CREATED);

        } catch (Exception e) {
            return ResponseBuilder.toJson(Responses.INTERNAL_SERVER_ERROR);
        }
    }
}
