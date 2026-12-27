# LPS follow-up plan API: Consumer guide

[![Build Status](https://github.com/navikt/lps-oppfolgingsplan-mottak/actions/workflows/build-and-deploy.yaml/badge.svg)](https://github.com/navikt/lps-oppfolgingsplan-mottak/actions/workflows/build-and-deploy.yaml)

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=Kotlin&logoColor=white)](https://kotlinlang.org/)
[![Ktor](https://img.shields.io/badge/Ktor-%23087CFA.svg?style=for-the-badge&logo=Ktor&logoColor=white)](https://ktor.io/)
[![Postgresql](https://img.shields.io/badge/PostgreSQL-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=for-the-badge&logo=apache-kafka&logoColor=white)](https://kafka.apache.org/g/)

## Environments

[🚀 Production](https://lps-oppfolgingsplan-mottak.nav.no)

[🛠️ Development](https://lps-oppfolgingsplan-mottak.ekstern.dev.nav.no)

## OpenAPI
The OpenAPI specification for the API is available at https://lps-oppfolgingsplan-mottak.nav.no/swagger

This API allows for the submission of
a [follow-up plan (oppfølgingsplan)](https://www.nav.no/arbeidsgiver/oppfolgingsplan) to NAV and/or the general
practitioner. This API supports <i>delegation</i>,
which means that you as the API consumer are acting on behalf of another company/end-user. The API also supports
integration without <i>delegation</i>, which means
that you are submitting a follow-up plan on behalf of your own company.
This API is governed by the [terms of use](https://www.nav.no/_/attachment/inline/1dd039e8-08ec-4b65-9a85-f4d081b8feae:ef802133524bcc2529f65b8f24b0d9635665150c/Bruksvilk%C3%A5r%20-%20Navs%20API%20for%20elektronisk%20innsending%20av%20oppf%C3%B8lgingsplan%20fra%20sluttbrukersystem.pdf), and by accessing or using this API, you acknowledge and agree to these terms.

## 🎯 Target audience

This README is primarily intended for "Lønns- og personalsystemer" (Payroll and HR Systems) that wants to integrate with
NAV for submitting follow-up plans.

## 🚀 Getting started: Production guide

### 1. The employer must delegate rights to act on their behalf (optional)

<i>This step is not necessary if you are acting on behalf of your own company.</i>

To submit a follow-up plan on behalf of an employer, the employer must delegate rights to the API (scope) to you as an
LPS system. This is done
in Altinn. Please refer to
the [Altinn documentation](https://docs.altinn.studio/nb/api/authentication/delegate-scopes/). Please note
that the employer can find our API by searching for <i>"Oppfølgingsplan"</i> in Altinn, in the menu for <i>"Tilgang til
programmeringsgrensesnitt - API"</i>.

### 2. Configure a maskinporten-client

In order to use the API, you need to have a Maskinporten client configured. Please refer to
the [Maskinporten documentation](https://docs.digdir.no/docs/Maskinporten/maskinporten_guide_apikonsument).

### 3. Retrieve a Maskinporten token

To retrieve a Maskinporten token, you need to send a POST request to the Maskinporten token
endpoint. Please refer to
the [Maskinporten documentation](https://docs.digdir.no/docs/Maskinporten/maskinporten_summary.html) for more
information.
<br>

- Scope to be used when requesting token: `nav:oppfolgingsplan/lps.write`


🧪 OR use Bruno API Collections

We provide API collections to help you test and explore the API.

### Bruno (Recommended)

We now provide a **Bruno collection** for testing the API. Bruno is an open-source, Git-friendly API client. You can find the collection in the repository under the `/bruno` folder.

To use it:
1. [Download Bruno](https://www.usebruno.com)
2. Open the `/bruno` collection folder in Bruno (Open Collection)
3. Configure your environment variables (Maskinporten credentials, etc.) as described in the collection documentation.
4. Start testing the API using the pre-configured requests in the collection.

### Postman (Legacy)

We still provide instructions on how to configure Postman to get Maskinporten token, but we do not provide a collection ready for import and use.

### 4. Verify integration (optional)

If you want to verify that the integration works as expected, you can use the `verify-integration` endpoint. Please
refer to
the [Swagger documentation](https://lps-oppfolgingsplan-mottak.ekstern.dev.nav.no/swagger) for more information. Please
note that you will need to provide a valid Maskinporten token in the Authorization header.

### 5. Submit a follow-up plan

To submit a follow-up plan, you need to send a POST request with the required payload. The API will return a unique
uuid, which can be used later to check the sending status. Please refer to
the [Swagger documentation](https://lps-oppfolgingsplan-mottak.ekstern.dev.nav.no/swagger) for more information. Please
note that you will need to provide a valid Maskinporten token in the Authorization header.

### 6. Check the sending status (optional)

To check the sending status of a follow-up plan, you need to send a GET request with the uuid you received when
submitting the follow-up plan. Please refer to
the [Swagger documentation](https://lps-oppfolgingsplan-mottak.ekstern.dev.nav.no/swagger) for more information. Please
note that you will need to provide a valid Maskinporten token in the Authorization header.

## 🧪 Testing guide for delegated setup

Please refer
to [NAV's guide for testing delegable API's](https://github.com/navikt/nav-ekstern-api-dok/blob/main/api-dok/teste-delegerbart-api/teste-delegerbart-api.md)

## 🧪 Testing guide for non-delegated setup

Please refer
to [NAV's guide for testing API's](https://github.com/navikt/nav-ekstern-api-dok/blob/main/api-dok/teste-api/teste-api.md)

## 🧪 Test users

Testdata for employee users: We have created 2 test users that skip the requirements for valid work relationship, and valid sick leave. Work relationship and sick leave testdata requires manual setup from us in Nav, so we have made these two users to make it easier testing without our involvement. The employeeIdentificationNumbers are 05908399546 and 01898299631.

## Error Codes

If you get an error, we will provide an ApiError object in the response body.
An ApiError will contain the following fields:

<pre>
- status: HttpStatusCode
- type: ErrorType
- message: String
</pre>

| Status | Type                           | Example Message                                                                                     | Description                                                                                             |
| ------ | ------------------------------ | --------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| 400    | VALIDATION_ERROR               | Invalid employee identification number                                                              | The employeeIdentificationNumber field does not match the required format (11 digits).                  |
| 400    | VALIDATION_ERROR               | needsHelpFromNav cannot be true if sendPlanToNav is false                                           | If you are not sending the plan to NAV, then you cannot ask from help from NAV                          |
| 400    | VALIDATION_ERROR               | needsHelpFromNavDescription is obligatory if needsHelpFromNav is true                               | If you need help from NAV, then a description of what you need help with is mandatory.                  |
| 400    | VALIDATION_ERROR               | needsHelpFromNavDescription must be null if needsHelpFromNav is false                               | If `needsHelpFromNav` is `false`, omit the description or send `null`. Empty strings are not accepted.  |
| 400    | VALIDATION_ERROR               | employeeHasNotContributedToPlanDescription is mandatory if employeeHasContributedToPlan = false     | If the employee has not contributed to the plan, then a description of why not is mandatory.            |
| 400    | VALIDATION_ERROR               | employeeHasNotContributedToPlanDescription should not be set if employeeHasContributedToPlan = true | If the employee has not contributed to the plan, then a description of why not should not be sent       |
| 401    | AUTHENTICATION_ERROR           | JWT is expired                                                                                      | The maskinporten-token is invalid. Please check message for the specific error.                         |
| 403    | NO_ACTIVE_SENT_SYKMELDING      | No active sykmelding sent to employer                                                               | There is no active sykmelding, or the sykmelding is not sent to the employer                            |
| 403    | NO_ACTIVE_EMPLOYMENT           | No active employment relationship found for given orgnumber                                         | We could not find arbeidsforhold for the orgnumber provided by maskinporten                             |
| 404    | GENERAL_PRACTITIONER_NOT_FOUND | General practitioner was not found                                                                  | The general practitioner was not found. Please ensure that it is correctly registered for the employee. |
| 404    | EMPLOYEE_NOT_FOUND             | Could not find requested person in our systems                                                      | This employeeIdentificationNumber is not registered in NAV's systems.                                   |
| 404    | FOLLOWUP_PLAN_NOT_FOUND        | The follow-up plan with a given uuid was not found                                                  | The follow-up plan with a given uuid was not found. Only relevant for the status-endpoint.              |

## 🎬 Demo

We have created a demo-app, which acts as an example of how you can implement the API. Here you will find relevant
input-fields with headers and descriptions for our API. When you fill out the demo-form, it will finally retrieve a
maskinporten-token on behalf of a random test-user, and submit this to our API on our test server. On the last page you
will be able to download a PDF, which looks similar to the PDF generated in production. <br>

Please note that the demo app only showcases the fields relevant for the API. This means that you are not limited to
these fields (and functionality) in your own application! We encourage you to customize the form to fit your own needs.
For example could `sykmeldingsgrad` be a relevant field for leaders, however NAV does not need this information, and it
is therefore not included in the API. <br>

- [Link to demo app](https://demo.ekstern.dev.nav.no/oppfolgingsplan-lps)
- [Link to demo repository](https://github.com/navikt/oppfolgingsplan-lps-demo)

## ✉️ Contact

Please write an email to **nav.it.team.esyfo@nav.no** if you have questions about the API.
Questions about maskinporten or Altinn must be directed to Digdir/Altinn.

<br>
<details>
<summary><b>🛠️🛠️ For NAV Developers 🛠️🛠️</b></summary>

## Technical

<hr>

### 🚀 Setup

- Installer og konfigurer [Detect IDEA plugin](https://plugins.jetbrains.com/plugin/10761-detekt) for live kodeanalyse
- Installer [Kotest IDEA plugin](https://plugins.jetbrains.com/plugin/14080-kotest) for å kjøre tester

Set [target JVM version](https://www.jetbrains.com/help/idea/compiler-kotlin-compiler.html#kotlin-compiler-jvm-settings) til 25.

### 🛠️ Hvordan sette opp sendt sykmelding for en ansatt

1. Gå til dolly: https://dolly.ekstern.dev.nav.no/
2. Lag en ny bruker med arbeidsforhold til det du satte opp for sluttbruker-org
3. Gå til sykmeldingmock: https://teamsykmelding-mock.ansatt.dev.nav.no/sykmelding/opprett?was-old=true
4. Mock en sykmelding for den ansatte du lagde i dolly
5. Gå til ditt sykefravær: https://www.ekstern.dev.nav.no/syk/sykefravaer
6. Send inn sykmeldingen til arbeidsgiver

### 🗺️ Div dokumentasjon

| Description          | Url                                                                |
| -------------------- | ------------------------------------------------------------------ |
| Testing library      | https://kotest.io/                                                 |
| Mocking library      | https://mockk.io/                                                  |
| Static code analysis | https://detekt.dev/                                                |
| Maskinporten         | https://docs.digdir.no/docs/Maskinporten/maskinporten_summary.html |
| Swagger test         | https://lps-oppfolgingsplan-mottak.ekstern.dev.nav.no/swagger      |
| Demo application     | https://demo.ekstern.dev.nav.no/oppfolgingsplan-lps                |

</details>
