package utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import db.DatabaseHelper;
import utils.responses.ResponseBuilder;
import utils.responses.Responses;

public final class JwtUtils {

    private static final Gson gson = new Gson();

    private JwtUtils() {}

    public static DecodedJWT validateToken(JsonObject json) throws Exception {
        if (json == null || !json.has("token")) {
            throw new JwtException(ResponseBuilder.toJson(Responses.UNPROCESSABLE_ENTITY));
        }

        String token = json.get("token").getAsString();

        if (DatabaseHelper.tokenInvalido(token)) {
            throw new JwtException(ResponseBuilder.toJson(Responses.UNAUTHORIZED));
        }

        try {
            Algorithm algorithm = Algorithm.HMAC256(JwtConstants.SECRET);
            JWTVerifier verifier = JWT.require(algorithm).build();
            return verifier.verify(token);
        } catch (JWTVerificationException e) {
            throw new JwtException(ResponseBuilder.toJson(Responses.UNAUTHORIZED));
        }
    }

    public static class JwtException extends Exception {
        private final String jsonResponse;

        public JwtException(String jsonResponse) {
            super(jsonResponse);
            this.jsonResponse = jsonResponse;
        }

        public String getJsonResponse() {
            return jsonResponse;
        }
    }
}
