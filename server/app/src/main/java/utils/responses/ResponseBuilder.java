package utils.responses;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.Map;

public final class ResponseBuilder {
    private static final Gson gson = new Gson();

    private ResponseBuilder() {}

    public static String toJson(BaseResponse response) {
        return gson.toJson(response);
    }

    public static String build(Map<String, Object> fields) {
        JsonObject json = new JsonObject();
        for (Map.Entry<String, Object> entry : fields.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Number) {
                json.addProperty(entry.getKey(), (Number) value);
            } else if (value instanceof Boolean) {
                json.addProperty(entry.getKey(), (Boolean) value);
            } else {
                json.addProperty(entry.getKey(), value.toString());
            }
        }
        return gson.toJson(json);
    }
}
