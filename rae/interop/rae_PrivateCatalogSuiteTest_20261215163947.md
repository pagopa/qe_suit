# 20261215 Report Analisi Esiti (RAE) PrivateCatalogSuiteTest QA

| Campo | Valore |
| --- | --- |
| Release | 2.26.0 |
| Scope | NIGHTLY |
| Issue Jira | https://pagopa.atlassian.net/browse/QA-19657 |
| Data e ora | 2026-12-15T16:25:01Z |
| Durata | 00:14:13 |
| Numero KO | 1 |
| Run GitHub Actions | https://github.com/pagopa/qe_suit/actions/runs/49588587428/attempts/1 |
| Suite | PrivateCatalogSuiteTest |
| Ambiente | qa |
| Executor | Vincenzo-Massaro |
| Source branch | feature/QA-19657 |

### Guida alla compilazione dei campi

- **Result** *(obbligatorio)*: descrivere il motivo del KO e l’esito dell’analisi in modo chiaro e sintetico, senza ripercorrere i singoli passaggi dell’indagine.
- **Procedure** *(obbligatorio)*: documentare passo per passo le verifiche svolte per arrivare al risultato. Se è già stato effettuato un intervento, includere il link alla PR o al ticket relativo.
- **BUG SUITE**: indicare il ticket Jira relativo a un difetto della suite di test. Obbligatorio se non è presente un BUG PRODOTTO, salvo i casi motivati nella nota.
- **BUG PRODOTTO**: indicare il ticket Jira relativo a un difetto del prodotto. Se il problema riguarda componenti esterni (ad esempio SelfCare) e non esiste un ticket, spiegare il motivo nel campo Result. Obbligatorio se non è presente un BUG SUITE, salvo i casi motivati nella nota.

> **Nota:** in assenza di ticket specifici, l’analisi si basa esclusivamente sulle informazioni riportate in **Result** e **Procedure**.

## 0 - KO DOVUTI A BUG DI PRODOTTO NOTI

<details>
<summary>Mostra/nascondi 0 KO</summary>

Nessun fallimento.

</details>

## 0 - KO DOVUTI A BUG DI SUITE NOTI

<details>
<summary>Mostra/nascondi 0 KO</summary>

Nessun fallimento.

</details>

## 1 - KO DA ANALIZZARE

<details>
<summary>Mostra/nascondi 1 KO</summary>

### 1. [PRIVATE_CATALOG_ORDERING_PAGINATION_3] Con una parola chiave la rilevanza precede l'ordinamento richiesto [Given=BFF,When=BFF,Then=BFF]

**RESULT**

Il test richiede che la rilevanza preceda l'ordinamento richiesto, così che un e-service la cui parola cercata compare già nel nome dovrebbe figurare prima rispetto a uno il cui compare nella descrizione

**PROCEDURE**

L'analisi dei log non ha lasciato spazio ai dubbi: gli e-services restituiti non sono nell'ordine previsto dal test

**LINK PROD BUG:** https://pagopa.atlassian.net/browse/PIN-11879

**ERROR LOG**

````text
org.opentest4j.AssertionFailedError: [Catalog results at offset 0] 
Expecting actual:
  [8748e1c7-c6eb-4e1b-8a01-61b42a006274, f59255a3-3e99-4fb8-915f-0051d966e408]
to contain exactly (and in same order):
  [f59255a3-3e99-4fb8-915f-0051d966e408, 8748e1c7-c6eb-4e1b-8a01-61b42a006274]
but there were differences at these indexes:
  - element at index 0: expected "f59255a3-3e99-4fb8-915f-0051d966e408" but was "8748e1c7-c6eb-4e1b-8a01-61b42a006274"
  - element at index 1: expected "8748e1c7-c6eb-4e1b-8a01-61b42a006274" but was "f59255a3-3e99-4fb8-915f-0051d966e408"

	at it.pagopa.interop.common.eservice.application.EServiceCatalogUseCase.shouldContainInOrder(EServiceCatalogUseCase.java:67)
	at it.pagopa.interop.common.eservice.infrastructure.cucumber.EServiceCatalogAssertionSteps.shouldContainEServicesInOrder(EServiceCatalogAssertionSteps.java:58)
	at ✽.tra i risultati della ricerca sono presenti, in quest'ordine, i seguenti e-service:(classpath:feature-expanded/catalog/private-catalog-ordering-pagination.feature:65)

````

</details>
