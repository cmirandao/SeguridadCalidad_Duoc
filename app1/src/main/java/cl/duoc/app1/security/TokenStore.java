package cl.duoc.app1.security;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public void setToken(String username, String token) {
        if (username != null && token != null) {
            tokens.put(username, token);
        }
    }

    public String getToken(String username) {
        return username != null ? tokens.get(username) : null;
    }

    public void removeToken(String username) {
        if (username != null) {
            tokens.remove(username);
        }
    }

    public boolean isValid(String username, String token) {
        return username != null && token != null && token.equals(tokens.get(username));
    }
}
