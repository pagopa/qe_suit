package it.pagopa.send.bff.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.infrastructure.contract.http.HttpContractValidator;
import it.pagopa.infrastructure.fuzzing.FuzzEngine;
import it.pagopa.infrastructure.objectgraph.ObjectGraphDecomposer;
import it.pagopa.send.common.infrastructure.contract.SendHttpContractValidator;
import it.pagopa.send.common.kernel.context.CurrentUserSession;
import it.pagopa.send.common.user.domain.UserProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Validator dei contract test di fuzzing sulle API BFF: stessa policy di {@link BffApiContractConfig},
 * con lo status di successo dell'operazione testata.
 * <p>
 * Non e' un bean {@link SendHttpContractValidator}: i test di autorizzazione lo iniettano per tipo e
 * un secondo bean li renderebbe ambigui.
 */
@Component
public class BffContractValidatorFactory {

    private final SendHttpContractValidator ok;
    private final SendHttpContractValidator accepted;

    public BffContractValidatorFactory(
            ObjectMapper objectMapper,
            @Qualifier("payloadFuzzEngine") FuzzEngine payloadFuzzEngine,
            @Qualifier("pathParamsFuzzEngine") FuzzEngine pathParamsFuzzEngine,
            @Qualifier("queryParamsFuzzEngine") FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        this.ok = validator(BffApiContractConfig.SUCCESS_STATUS, objectMapper, payloadFuzzEngine, pathParamsFuzzEngine,
                queryParamsFuzzEngine, objectGraphDecomposer, currentUserSession, userProvider);
        this.accepted = validator(BffApiContractConfig.ACCEPTED_STATUS, objectMapper, payloadFuzzEngine, pathParamsFuzzEngine,
                queryParamsFuzzEngine, objectGraphDecomposer, currentUserSession, userProvider);
    }

    /** Operazioni con successo 200 (ricerca, letture, download, preload). */
    public SendHttpContractValidator ok() {
        return ok;
    }

    /** Operazioni con successo 202 (invio e annullamento notifica). */
    public SendHttpContractValidator accepted() {
        return accepted;
    }

    private static SendHttpContractValidator validator(
            int successStatus,
            ObjectMapper objectMapper,
            FuzzEngine payloadFuzzEngine,
            FuzzEngine pathParamsFuzzEngine,
            FuzzEngine queryParamsFuzzEngine,
            ObjectGraphDecomposer objectGraphDecomposer,
            CurrentUserSession currentUserSession,
            UserProvider userProvider
    ) {
        HttpContractValidator delegate = new HttpContractValidator(objectMapper, payloadFuzzEngine, pathParamsFuzzEngine,
                queryParamsFuzzEngine, objectGraphDecomposer, BffApiContractConfig.policy(successStatus));
        return new SendHttpContractValidator(delegate, currentUserSession, userProvider);
    }
}
