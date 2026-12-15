package it.pagopa.interop.bff.client.application;

import it.pagopa.interop.common.client.application.command.ClientCreationCommand;
import it.pagopa.interop.common.client.application.command.ClientKeyCreationCommand;
import it.pagopa.interop.common.client.domain.ClientKind;
import it.pagopa.interop.common.kernel.domain.User;
import it.pagopa.interop.common.kernel.domain.UserRef;
import it.pagopa.interop.generated.openapi.clients.bff.model.ClientSeed;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Getter
@NoArgsConstructor
public class BffClientCreationCommand implements ClientCreationCommand {

    @NotNull
    private ClientSeed clientSeed = new ClientSeed();
    private UserRef admin;
    private String alias;
    private final List<UserRef> users = new ArrayList<>();
    private final List<BffClientKeyCreationCommand> keysCommands = new ArrayList<>();

    @NotNull
    private ClientKind clientKind;

    private BffClientCreationCommand(ClientSeed clientSeed) {
        this.clientSeed = clientSeed;
    }

    public static BffClientCreationCommand from(ClientSeed seed) {
        return new BffClientCreationCommand(seed);
    }

    @Override
    public ClientCreationCommand name(String name) {
        clientSeed.name(name);
        return this;
    }

    @Override
    public ClientCreationCommand description(String description) {
        clientSeed.description(description);
        return this;
    }

    @Override
    public ClientCreationCommand alias(@Nullable String alias) {
        this.alias = alias;
        return this;
    }

    @Override
    public ClientCreationCommand kind(ClientKind kind) {
        clientKind = kind;
        return this;
    }

    @Override
    public ClientCreationCommand users(List<UserRef> users) {
        this.users.addAll(users);
        clientSeed.members(users.stream().map(UserRef::getUser).map(User::getUserId).toList());
        return this;
    }

    @Override
    public ClientCreationCommand keys(List<Consumer<ClientKeyCreationCommand>> keys) {
        this.keysCommands.addAll(
                keys.stream()
                        .map(keyConfigurer -> {
                            BffClientKeyCreationCommand command = new BffClientKeyCreationCommand();
                            keyConfigurer.accept(command);
                            return command;
                        })
                        .toList()
        );

        return this;
    }

    @Override
    public ClientCreationCommand admin(UserRef adminRef) {
        this.admin = adminRef;
        return this;
    }
}
