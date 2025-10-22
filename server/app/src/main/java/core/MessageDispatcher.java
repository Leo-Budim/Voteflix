package core;

import com.google.gson.*;
import core.handlers.authentication.LoginHandler;
import core.handlers.authentication.LogoutHandler;
import core.handlers.users.CreateUserHandler;
import core.handlers.users.DeleteSelfUserHandler;
import core.handlers.users.GetSelfUserHandler;
import core.handlers.users.ListUsersHandler;
import core.handlers.users.UpdateSelfUserHandler;
import utils.responses.ResponseBuilder;
import utils.responses.Responses;

public class MessageDispatcher {
    private final Gson gson = new Gson();

    public String dispatch(String jsonString) {
        try {
            JsonObject json = gson.fromJson(jsonString, JsonObject.class);
            String operacao = json.get("operacao").getAsString();

            OperationHandler handler = switch (operacao.toUpperCase()) {
                case "CRIAR_USUARIO" -> new CreateUserHandler();
                case "LOGIN" -> new LoginHandler();  
                case "LISTAR_PROPRIO_USUARIO" -> new GetSelfUserHandler();
                case "LISTAR_USUARIOS" -> new ListUsersHandler();
                case "EDITAR_PROPRIO_USUARIO" -> new UpdateSelfUserHandler();
                case "EXCLUIR_PROPRIO_USUARIO" -> new DeleteSelfUserHandler();
                case "LOGOUT" -> new LogoutHandler(); 
                default -> null;
            };

            if (handler == null) {
                return ResponseBuilder.toJson(Responses.BAD_REQUEST);
            }

            return handler.handle(json);

        } catch (JsonSyntaxException e) {
            JsonObject error = new JsonObject();
            error.addProperty("status", "422");
            return gson.toJson(error);
        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("status", "500");
            error.addProperty("erro", e.getMessage());
            return gson.toJson(error);
        }
    }
}
