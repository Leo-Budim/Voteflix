package core;

import com.google.gson.JsonObject;

public interface OperationHandler {
    String handle(JsonObject json);
}
