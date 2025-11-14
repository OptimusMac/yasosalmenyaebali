package ru.optimus.optishop.service;

import org.springframework.stereotype.Service;
import ru.optimus.optishop.token.TokenContainer;
import ru.optimus.optishop.token.UserToken;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class TokenService {
    private final TokenContainer tokenContainer;

    public TokenService(TokenContainer tokenContainer) {
        this.tokenContainer = tokenContainer;
    }

    public UserToken registerUser(String username) {
        Instant joinTime = Instant.now();

        Optional<UserToken> existingToken = tokenContainer.findValidTokenByUsername(username);

        if (existingToken.isPresent()) {
            System.out.println("User " + username + " already has active token, refreshing...");
            tokenContainer.invalidateUserTokens(username);
        }

        return tokenContainer.createToken(username, joinTime);
    }

    public boolean isTokenValid(String username) {
        return findValidTokenByUsername(username).isPresent();
    }

    public Optional<UserToken> findValidTokenByUsername(String username) {
        return tokenContainer.findValidTokenByUsername(username);
    }

    public Optional<UserToken> findValidTokenByTransactionId(String transactionId) {
        return tokenContainer.findValidTokenByTransactionId(transactionId);
    }

    public boolean validateToken(String tokenId) {
        return tokenContainer.findValidToken(tokenId).isPresent();
    }

    public UserToken getValidToken(String tokenId) {
        return tokenContainer.findValidToken(tokenId)
                .orElseThrow(() -> new SecurityException("Invalid or expired token"));
    }

    public UserToken getValidTokenByTransactionId(String transactionId) {
        return tokenContainer.findValidTokenByTransactionId(transactionId)
                .orElseThrow(() -> new SecurityException("Invalid transaction"));
    }

    public void logoutUser(String username) {
        tokenContainer.invalidateUserTokens(username);
    }

    public void logoutByToken(String tokenId) {
        tokenContainer.invalidateToken(tokenId);
    }

    public Map<String, Object> getTokenStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalActiveTokens", tokenContainer.getActiveTokensCount());
        stats.put("allActiveTokens", tokenContainer.getAllActiveTokens());
        return stats;
    }

    public Optional<UserToken> findValidTokenByJwt(String jwtToken) {
        return tokenContainer.findValidTokenByJwt(jwtToken);
    }
}