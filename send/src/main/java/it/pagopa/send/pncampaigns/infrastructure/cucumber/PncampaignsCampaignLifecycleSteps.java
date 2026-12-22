package it.pagopa.send.pncampaigns.infrastructure.cucumber;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import it.pagopa.send.common.journey.application.SendJourney;
import it.pagopa.send.common.user.domain.User;
import org.springframework.beans.factory.annotation.Value;

import java.util.Map;
import java.util.UUID;

public class PncampaignsCampaignLifecycleSteps {
    private final SendJourney sendJourney;
    private final CampaignScenarioContext scenarioContext;
    private final String workflowId;
    private final String taxonomyCode;
    private final String openCampaignId;
    private final String privateCampaignId;
    private final String statisticsCampaignId;
    private final String campaignSenderId;
    private String updatedCampaignTitle;

    public PncampaignsCampaignLifecycleSteps(
            SendJourney sendJourney,
            CampaignScenarioContext scenarioContext,
            @Value("${pn.campaign.contract.workflow-id:}") String workflowId,
            @Value("${pn.campaign.contract.taxonomy-code:}") String taxonomyCode,
            @Value("${pn.campaign.contract.open-campaign-id:}") String openCampaignId,
            @Value("${pn.campaign.contract.private-campaign-id:}") String privateCampaignId,
            @Value("${pn.campaign.contract.statistics-campaign-id:}") String statisticsCampaignId,
            @Value("${pn.campaign.senderId:}") String campaignSenderId
    ) {
        this.sendJourney = sendJourney;
        this.scenarioContext = scenarioContext;
        this.workflowId = workflowId;
        this.taxonomyCode = taxonomyCode;
        this.openCampaignId = openCampaignId;
        this.privateCampaignId = privateCampaignId;
        this.statisticsCampaignId = statisticsCampaignId;
        this.campaignSenderId = campaignSenderId;
    }

    @Given("per la PA {user} sono disponibili l'ID di un template di workflow caricato nell'ambiente e un codice della Tassonomia SEND da associare alla campagna")
    public void verifyCampaignPrerequisites(User sender) {
        sendJourney.withCampaignSender(sender)
                .withCampaignPrerequisites(
                requireConfiguredValue(workflowId, "pn.campaign.contract.workflow-id"),
                requireConfiguredValue(taxonomyCode, "pn.campaign.contract.taxonomy-code"));
    }

    @When("la PA {user} crea una nuova campagna di test")
    public void createCampaign(User sender) {
        String title = "QE Campaign " + UUID.randomUUID();
        sendJourney.withCampaignSender(sender)
                .createCampaign(title);
    }

    @When("la PA {user} attiva la campagna appena creata")
    public void activateCreatedCampaign(User sender) {
        sendJourney.withCampaignSender(sender)
                .activateCreatedCampaign();
    }

    @Given("per la PA {user} è predisposta una campagna di test in stato {string}")
    public void prepareCampaignInState(User sender, String status) {
        sendJourney.withCampaignSender(sender);
        if ("DRAFT".equals(status)) {
            sendJourney.loadCampaignFixture(
                    requireConfiguredValue(openCampaignId, "pn.campaign.contract.open-campaign-id"),
                    status);
            return;
        }
        if ("IN_PROGRESS".equals(status)) {
            sendJourney.withCampaignPrerequisites(
                            requireConfiguredValue(workflowId, "pn.campaign.contract.workflow-id"),
                            requireConfiguredValue(taxonomyCode, "pn.campaign.contract.taxonomy-code"))
                    .createCampaign("QE Campaign close " + UUID.randomUUID())
                    .activateCreatedCampaign()
                    .assertCampaignStatus(status);
            return;
        }
        throw new IllegalArgumentException("Stato di predisposizione campagna non supportato: " + status);
    }

    @When("la PA {user} aggiorna i dati della campagna")
    public void updateCampaign(User sender) {
        updatedCampaignTitle = "QE Campaign updated " + UUID.randomUUID();
        sendJourney.withCampaignSender(sender)
                .updateOpenCampaign(updatedCampaignTitle);
    }

    @Then("il dettaglio della campagna contiene i dati aggiornati")
    public void assertUpdatedCampaignDetails() {
        sendJourney.assertCampaignTitle(
                requireConfiguredValue(updatedCampaignTitle, "titolo aggiornato della campagna"));
    }

    @When("la PA {user} chiude la campagna")
    public void closeCampaign(User sender) {
        sendJourney.withCampaignSender(sender)
                .closeCampaign();
    }

    @Given("è predisposta una campagna di test per la PA {user}")
    public void preparePrivateCampaignFixture(User sender) {
        sendJourney.withCampaignSender(sender)
                .withPrivateCampaignFixture(
                        requireConfiguredValue(campaignSenderId, "pn.campaign.senderId"),
                        requireConfiguredValue(privateCampaignId, "pn.campaign.contract.private-campaign-id"));
    }

    @When("il servizio client recupera il dettaglio usando l'identificativo della campagna e quello del mittente")
    public void retrievePrivateCampaign() {
        sendJourney.retrievePrivateCampaign();
    }

    @Then("il dettaglio restituisce la campagna richiesta")
    public void assertPrivateCampaign() {
        sendJourney.assertPrivateCampaignMatchesFixture();
    }

    @Given("per la PA {user} è predisposta una campagna di test con almeno una comunicazione bonaria accettata")
    public void prepareStatisticsCampaignFixture(User sender) {
        sendJourney.withCampaignSender(sender)
                .withStatisticsCampaignFixture(
                        requireConfiguredValue(campaignSenderId, "pn.campaign.senderId"),
                        requireConfiguredValue(
                                statisticsCampaignId,
                                "pn.campaign.contract.statistics-campaign-id"));
    }

    @When("il servizio interno richiede le statistiche della campagna")
    public void retrieveCampaignStatistics() {
        sendJourney.retrieveCampaignStatistics();
    }

    @Then("la risposta contiene l'identificativo della campagna e i contatori aggregati")
    public void assertCampaignStatistics() {
        sendJourney.assertCampaignStatistics();
    }

    @When("la PA {user} prepara una comunicazione bonaria associata alla campagna appena creata")
    public void prepareInformalNotification(User sender) {
        sendJourney.withInformalSender(sender)
                .prepareInformalNotification(
                        Map.of("campaignId", scenarioContext.getCampaign().campaignId()));
    }

    @Then("la campagna risulta in stato {string}")
    public void assertCampaignStatus(String expectedStatus) {
        sendJourney.assertCampaignStatus(expectedStatus);
    }

    @Then("l'operazione non è consentita e viene restituito un errore")
    public void assertCampaignOperationRejected() {
        sendJourney.assertCampaignOperationRejected();
    }

    @Then("la campagna è presente nell'elenco e il dettaglio riporta i dati attesi")
    public void assertCampaignListedWithExpectedDetails() {
        sendJourney.assertCampaignListedWithExpectedDetails();
    }

    @Then("la comunicazione bonaria viene accettata per l'invio")
    public void assertInformalNotificationAccepted() {
        sendJourney.assertLastNotificationAcceptedForProcessing();
    }

    private static String requireConfiguredValue(String value, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Configurare la proprietà richiesta: " + propertyName);
        }
        return value;
    }
}
