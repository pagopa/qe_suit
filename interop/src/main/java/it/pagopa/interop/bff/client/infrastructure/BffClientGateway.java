package it.pagopa.interop.bff.client.infrastructure;

import com.fasterxml.jackson.core.JsonProcessingException;
import it.pagopa.application.context.EntityStore;
import it.pagopa.application.context.LastApiResponseStore;
import it.pagopa.infrastructure.response.ApiResponse;
import it.pagopa.infrastructure.template.action.TestChain;
import it.pagopa.infrastructure.template.action.strategy.PollingStrategy;
import it.pagopa.interop.bff.client.application.BffClientCreationCommand;
import it.pagopa.interop.bff.client.application.BffClientKeyCreationCommand;
import it.pagopa.interop.bff.infrastructure.security.BffKeyRequestFactory;
import it.pagopa.interop.common.client.application.ClientGateway;
import it.pagopa.interop.common.client.application.command.ClientCreationCommand;
import it.pagopa.interop.common.client.application.command.ClientKeyCreationCommand;
import it.pagopa.interop.common.client.domain.Client;
import it.pagopa.interop.common.client.domain.ClientKey;
import it.pagopa.interop.common.kernel.domain.Channel;
import it.pagopa.interop.common.kernel.domain.ClientRef;
import it.pagopa.interop.common.kernel.domain.KeyRegistrationMaterial;
import it.pagopa.interop.common.kernel.domain.Tenant;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRef;
import it.pagopa.interop.common.purpose.domain.Purpose;
import it.pagopa.interop.generated.openapi.clients.bff.model.AddUsersToClientRequest;
import it.pagopa.interop.generated.openapi.clients.bff.model.ClientUpdateSeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.CreatedResource;
import it.pagopa.interop.generated.openapi.clients.bff.model.KeySeed;
import it.pagopa.interop.generated.openapi.clients.bff.model.PurposeAdditionDetailsSeed;
import it.pagopa.kernel.security.Key;
import it.pagopa.utils.jwt.JwtUtils;
import it.pagopa.utils.async.PollingUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.security.NoSuchAlgorithmException;

import static org.assertj.core.api.Assertions.assertThat;

@Service
@RequiredArgsConstructor
public class BffClientGateway implements ClientGateway {

    private final BffClientRestClient restClient;
    private final EntityStore entityStore;
    private final BffClientMapper mapper;
    private final BffKeyRequestFactory keyRequests;
    private final LastApiResponseStore lastApiResponseStore;

    @Override
    public Client getClient(ClientRef ref) {
        return restClient.getClient(ref.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(client ->{
                    Optional<Client> maybeClient = entityStore.getById(ref.id(), Client.class);
                    return mapper.toClientPreservingKeysAndUsers(client, maybeClient.orElse(null));
                })
                .updateContext()
                .get();
    }

    @Override
    public Client createClient(ClientCreationCommand creationCommand) {
        if (!(creationCommand instanceof BffClientCreationCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffClientCreationCommand");

        TestChain<CreatedResource> createClientChain = switch (bffCommand.getClientKind()) {
            case API -> restClient.createApiClient(bffCommand.getClientSeed());
            case CONSUMER -> restClient.createConsumerClient(bffCommand.getClientSeed());
        };

        Client createdClient = createClientChain
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(ref -> {
                    Client client = getClient(ClientRef.of(ref.getId()));

                    // Associo le chiavi se specificato dal command
                    bffCommand.getKeysCommands().forEach(keyCommand -> {
                        addKeys(client, keyCommand.getKeySeed());
                        client.getKeys().add(keyCommand.getKey());
                        client.getRegisteredKeys().add(
                                new ClientKey(keyCommand.getKeySeed().getName(), keyCommand.getKey())
                        );
                    });

                    // Associo i membri al client
                    List<UserRef> linkedUsers = bffCommand.getUsers();
                    client.getUsers().addAll(linkedUsers);

                    return client;
                })
                .updateContext(bffCommand.getAlias())
                .get();

        if(bffCommand.getAdmin() != null)
            return setAdmin(createdClient, bffCommand.getAdmin());
        else
            return createdClient;
    }

    @Override
    public void deleteClient(ClientRef ref) {
        restClient.deleteClient(ref.id())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .get();
    }

    @Override
    public Client addKey(Client client, ClientKeyCreationCommand keyCreationCommand) {
        if (!(keyCreationCommand instanceof BffClientKeyCreationCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffClientKeyCreationCommand");

        return restClient.addKey(client.getId(), bffCommand.getKeySeed())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map((Void) -> {
                    Client updatedClient = getClient(ClientRef.of(client.getId()));
                    updatedClient.getKeys().add(bffCommand.getKey());
                    updatedClient.getRegisteredKeys().add(
                            new ClientKey(bffCommand.getKeySeed().getName(), bffCommand.getKey())
                    );
                    return updatedClient;
                })
                .updateContext()
                .get();
    }

    @Override
    public Client addKeys(Client client, List<ClientKeyCreationCommand> keyCreationCommands) {
        var bffCommands = keyCreationCommands.stream()
                .map(cmd -> (BffClientKeyCreationCommand) cmd)
                .toList();
        var requests = bffCommands.stream()
                .map(BffClientKeyCreationCommand::getKeySeed)
                .toArray(KeySeed[]::new);

        addKeys(client, requests);
        Client updatedClient = getClient(ClientRef.of(client.getId()));
        bffCommands.forEach(cmd -> {
            updatedClient.getKeys().add(cmd.getKey());
            updatedClient.getRegisteredKeys().add(
                    new ClientKey(cmd.getKeySeed().getName(), cmd.getKey())
            );
        });
        entityStore.upsert(updatedClient);
        return updatedClient;
    }

    @Override
    public Client addUsersToClient(Client client, List<User> users) {
        AddUsersToClientRequest request = new AddUsersToClientRequest()
                .userIds(users.stream().map(User::getUserId).toList());

        return restClient.addUsers(client.getId(), request)
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map((Void) -> {
                    Client updatedClient = getClient(ClientRef.of(client.getId()));
                    if (updatedClient.getConsumerId() != null) {
                        Tenant tenant = Tenant.fromOrganizationId(updatedClient.getConsumerId());
                        users.stream()
                                .map(user -> UserRef.of(user, tenant))
                                .filter(ref -> !updatedClient.getUsers().contains(ref))
                                .forEach(updatedClient.getUsers()::add);
                    }
                    return updatedClient;
                })
                .updateContext()
                .get();
    }

    @Override
    public Client addPurpose(Client client, Purpose purpose) {
        PurposeAdditionDetailsSeed purposeSeed = new PurposeAdditionDetailsSeed()
                .purposeId(purpose.getId());

        restClient.linkPurpose(client.getId(), purposeSeed)
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getClient(ClientRef.of(client.getId())),
                updatedClient -> updatedClient.getPurposes().stream()
                        .anyMatch(linkedPurpose -> purpose.getId().equals(linkedPurpose.getId())),
                "Finalita %s non associata al client %s".formatted(purpose.getId(), client.getId())
        );
    }

    @Override
    public Client updateMetadata(Client client, String name, String description) {
        ClientUpdateSeed updateSeed = new ClientUpdateSeed()
                .name(name)
                .description(description);

        restClient.updateClient(client.getId(), updateSeed)
                .withPolling(PollingStrategy.UNTIL_SUCCESS);

        return PollingUtils.pollUntil(
                () -> getClient(ClientRef.of(client.getId())),
                updatedClient -> (name == null || Objects.equals(name, updatedClient.getName()))
                        && (description == null || Objects.equals(description, updatedClient.getDescription())),
                "Metadati attesi non ancora visibili per il client %s (nome: %s, descrizione: %s)"
                        .formatted(client.getId(), name, description)
        );
    }

    @Override
    public void tryToUpdateMetadata(Client client, String name, String description) {
        ClientUpdateSeed updateSeed = new ClientUpdateSeed()
                .name(name)
                .description(description);

        restClient.updateClient(client.getId(), updateSeed)
                .withoutPolling();
    }

    @Override
    public void shouldFailToUpdateMetadataAsForbidden() {
        assertThat(lastApiResponseStore.getLastResponse())
                .as("Risposta al tentativo di modifica dei metadati del client")
                .isNotNull()
                .extracting(ApiResponse::getStatusCode)
                .as("Modifica dei metadati del client vietata")
                .isEqualTo(403);
    }

    @Override
    public void shouldFailToUpdateMetadataAsMalformed() {
        assertThat(lastApiResponseStore.getLastResponse())
                .as("Risposta al tentativo di modifica dei metadati del client")
                .isNotNull()
                .extracting(ApiResponse::getStatusCode)
                .as("Modifica dei metadati del client malformata")
                .isEqualTo(400);
    }

    @Override
    public Client setAdmin(Client client, UserRef admin) {
        return restClient.setAdmin(client.getId(), admin.getUser().getUserId())
                .withPolling(PollingStrategy.UNTIL_SUCCESS)
                .map(updatedClient ->{
                    Optional<Client> maybeClient = entityStore.getById(updatedClient.getId(), Client.class);
                    return mapper.toClientPreservingKeysAndUsers(updatedClient, maybeClient.orElse(null));
                })
                .updateContext()
                .get();
    }

    @Override
    public boolean supports(Channel delimiter) {
        return delimiter == Channel.BFF;
    }

    @Override
    public void attemptClientKeyDeletion(Client client, Key key) {
        String keyId;
        try {
            keyId = JwtUtils.calculateKidFromPublicKey(key.pair().getPublic());
        } catch (NoSuchAlgorithmException | JsonProcessingException exception) {
            throw new IllegalStateException("Cannot calculate key ID for client " + client.getId(), exception);
        }
        restClient.deleteKey(client.getId(), keyId).withoutPolling();
    }

    private void addKeys(Client client, KeySeed... keySeeds) {
        Arrays.stream(keySeeds).forEach(keySeed ->
                restClient.addKey(client.getId(), keySeed)
                        .withPolling(PollingStrategy.UNTIL_SUCCESS)
        );
    }

    @Override
    public void attemptClientCreation(ClientCreationCommand command) {
        if (!(command instanceof BffClientCreationCommand bffCommand))
            throw new IllegalArgumentException("Command must be an instance of BffClientCreationCommand");
        TestChain<CreatedResource> request = switch (bffCommand.getClientKind()) {
            case API -> restClient.createApiClient(bffCommand.getClientSeed());
            case CONSUMER -> restClient.createConsumerClient(bffCommand.getClientSeed());
        };
        request.withoutPolling();
    }

    @Override
    public void attemptKeyRegistration(Client client, KeyRegistrationMaterial material, String name) {
        if (material == KeyRegistrationMaterial.REGISTERED_PUBLIC_KEY) {
            // Temporary diagnostic delay to check for conflicts with the setup writes.
            try {
                Thread.sleep(2000L);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted before duplicate client key registration", exception);
            }
        }
        restClient.addKey(client.getId(), keyRequests.registrationRequest(material, name, client.getKeys()))
                .withoutPolling();
    }

    @Override
    public void attemptPurposeAssociation(Client client, Purpose purpose) {
        restClient.linkPurpose(client.getId(), new PurposeAdditionDetailsSeed().purposeId(purpose.getId()))
                .withoutPolling();
    }
}
