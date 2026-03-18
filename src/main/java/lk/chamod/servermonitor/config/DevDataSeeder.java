package lk.chamod.servermonitor.config;

import lk.chamod.servermonitor.entity.Client;
import lk.chamod.servermonitor.repository.ClientRepository;
import lk.chamod.servermonitor.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DevDataSeeder implements CommandLineRunner {

    private final ClientRepository clientRepository;
    private final ApiKeyService apiKeyService;

    @Override
    public void run(String... args) {
        if (clientRepository.count() > 0) {
            log.info("Clients already exist, skipping seed");
            return;
        }

        Client client = Client.builder()
                .name("demo-client")
                .apiKeyHash("placeholder")
                .apiKeyPrefix("placeholder")
                .active(true)
                .build();
        client = clientRepository.save(client);

        String rawKey = apiKeyService.generateAndSaveKey(client);

        log.info("========================================");
        log.info("  DEV CLIENT CREATED");
        log.info("  Name:    demo-client");
        log.info("  API Key: {}", rawKey);
        log.info("  (Save this - shown once only)");
        log.info("========================================");
    }
}
