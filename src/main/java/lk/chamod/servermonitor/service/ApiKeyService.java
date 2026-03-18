package lk.chamod.servermonitor.service;

import lk.chamod.servermonitor.entity.Client;
import lk.chamod.servermonitor.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApiKeyService {

    private static final int KEY_LENGTH_BYTES = 32;
    private static final String KEY_PREFIX = "sm_";

    private final ClientRepository clientRepository;

    public String generateAndSaveKey(Client client) {
        String rawKey = generateRawKey();
        String prefix = rawKey.substring(0, Math.min(rawKey.length(), 12));

        client.setApiKeyHash(hashKey(rawKey));
        client.setApiKeyPrefix(prefix);
        clientRepository.save(client);

        return rawKey;
    }

    public Optional<Client> authenticate(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            return Optional.empty();
        }

        String prefix = rawKey.substring(0, Math.min(rawKey.length(), 12));
        String hash = hashKey(rawKey);

        return clientRepository.findByApiKeyPrefix(prefix).stream()
                .filter(Client::getActive)
                .filter(c -> c.getApiKeyHash().equals(hash))
                .findFirst();
    }

    private String generateRawKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[KEY_LENGTH_BYTES];
        random.nextBytes(bytes);
        return KEY_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashKey(String rawKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
