package it.pagopa.send.common.user.infrastructure;

import it.pagopa.infrastructure.channel.CurrentChannel;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Ruolo dell'utente in sessione, come chiave di routing per le implementazioni che cambiano tra mittente e
 * destinatario.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserType implements CurrentChannel<UserType> {

    private final CurrentUserSession currentUserSession;

    @Override
    public UserType getCurrentChannel() {
        return currentUserSession.getUser().getType();
    }

    @Override
    public void setCurrentChannel(UserType userType) {
        throw new UnsupportedOperationException("Il ruolo corrente è quello dell'utente in sessione");
    }
}
