# The MockServer fixtures

Each directory is a scenario, and each file in it the expectations of one service, which
`MockServerFixtures` loads into the suite's MockServer. Every file is
`integration-test/capture/normalise.jq`'s output of a capture made by
`docs/integration-test/capture.md`, and is never edited by hand; a service that changes is
captured again (`docs/integration-test/plan-integration-test.md` § Rules, Rule 5).

## fake-login

`POST /testability/fake` as `TSTNMT2321000156-DRAA` at `TSTNMT2321000156-ALMC`, origin `NORMAL`,
with cold caches. Loaded once per JVM by `IntegrationTestContainers.Dependencies`.

| What | Value |
|---|---|
| Captured | 2026-10-15 |
| intyg-proxy-service | checkout `9ffecefd` (2026-09-12), tag `v1.2.0.6`, `intygBomVersion=1.0.0.18` (its `gradle.properties` has no version of its own); image `localhost/intyg/intyg-proxy-service:built`, created 2026-09-17, whose `se.inera.vcs_ref` is empty, so the image's revision is not recorded and the row names the checkout |
| Fixture | `fake-login/intyg-proxy-service.json`: 10 expectations — `/api/v2/employee`, `/api/v1/credentialinformation`, and `/api/v1/unit` and `/api/v2/healthcareunitmembers` for each of 4 units |
| certificate-service, intygstjanst | recorded nothing, so no fixture |
| Normalisation | `normalise.jq` |
| Substitutions | none: the requests carry fixed hsaIds only |

## fake-login-nurse

`POST /testability/fake` as `TSTNMT2321000156-SKAA`, the nurse Anna Sjuksköterska, at
`TSTNMT2321000156-ALPC`, origin `NORMAL`, with cold caches: the login `fake-login` answers for DRAA
alone. Loaded with `fake-login` by `IntegrationTestContainers`, once per JVM, when the containers
start.

| What | Value |
|---|---|
| Captured | 2026-10-25 |
| Webcert | this checkout under bootRun, with `-DcommonVersion=4.5.0.1`, as in `fk7804-launch-djupintegration` |
| intyg-proxy-service | checkout `5eafc83e` (2026-10-14), `v1.2.0.6-2-g5eafc83e`; image `docker.drift.inera.se/intyg/intyg-proxy-service:latest`, created 2026-10-14, whose `se.inera.vcs_ref` `5eafc83e2b544f55e736e731fdfcef7ae1d50f46` is the checkout's |
| Fixture | `fake-login-nurse/intyg-proxy-service.json`: 10 expectations — `/api/v2/employee` and `/api/v1/credentialinformation` for SKAA, and `/api/v1/unit` and `/api/v2/healthcareunitmembers` for each of 4 units. The 8 unit expectations are the same requests as `fake-login`'s, with the same answers; whichever is loaded first answers them |
| certificate-service, intygstjanst | recorded nothing, so no fixture |
| Her ts-diabetes create | run in the same session after the export and not exported: `ts-diabetes` 4.2, patient `191212121212`, at ALPC, `MAXIMAL`, as `BrowserTestSupport.createDraft` sends it, 200. It asked certificate-service for `/api/certificatetypeinfo/ts-diabetes/exists` and `/testability/certificate/types/ts-diabetes`, and intyg-proxy-service for her `/api/v1/credentialinformation` and for `/api/v1/person`, recorded twice. Each is a request with the same answer in this fixture (her credentials) or in `ts-diabetes-create` (the rest), so the scenario has no second part |
| Normalisation | `normalise.jq` |
| Substitutions | none: the requests carry fixed hsaIds only |

## fake-login-admin

`POST /testability/fake` as `TSTNMT2321000156-VAAA`, the care administrator Alva Vårdadministratör,
VARDADMINISTRATOR, at `TSTNMT2321000156-ALPC`, origin `NORMAL`, with cold caches: `fake-login` and
`fake-login-nurse` answer for DRAA and SKAA alone.

| What | Value |
|---|---|
| Captured | 2026-10-26 |
| Webcert | this checkout under bootRun, with `-DcommonVersion=4.5.0.1`, as in `fk7804-launch-djupintegration` |
| intyg-proxy-service | as in `fake-login-nurse`: checkout `5eafc83e` (2026-10-14), `v1.2.0.6-2-g5eafc83e`; image `docker.drift.inera.se/intyg/intyg-proxy-service:latest`, created 2026-10-14, whose `se.inera.vcs_ref` `5eafc83e2b544f55e736e731fdfcef7ae1d50f46` is the checkout's |
| Fixture | `fake-login-admin/intyg-proxy-service.json`: 10 expectations — `/api/v2/employee` and `/api/v1/credentialinformation` for VAAA, and `/api/v1/unit` and `/api/v2/healthcareunitmembers` for each of 4 units. The 8 unit expectations are the same requests as `fake-login-nurse`'s, with the same answers; whichever is loaded first answers them |
| certificate-service, intygstjanst | recorded nothing, so no fixture |
| Normalisation | `normalise.jq` |
| Substitutions | none: the requests carry fixed hsaIds only |

## ts-diabetes-create and ts-diabetes-sign

One scenario in three parts, as `TsDiabetesSignIT` sends it, after a fake login as in `fake-login`
that no part records; the third, `ts-diabetes-print`, has a section of its own below.
`ts-diabetes-create`: testability's `POST /testability/certificate` of
`ts-diabetes` 4.2 for patient `191212121212`, `UNSIGNED`, `fillType` `MAXIMAL`. `ts-diabetes-sign`:
`GET /api/certificate/{id}`, `POST /api/certificate/{id}/sign` with what the read gave, fake
signing, `GET /api/certificate/{id}` again, and the register Webcert sends intygstjanst after it.
Loaded by `TsDiabetesSignIT`, the create part before the create and the sign part after it, for
each certificate.

| What | Value |
|---|---|
| Captured | 2026-10-15, certificate id `a35fcf11-107b-4b54-afea-0cf22100e606` |
| certificate-service | checkout `11e23de3` (2026-09-25), `v1.2.0.76-5-g11e23de3`; image `localhost/intyg/certificate-service:built`, created 2026-09-28, whose `se.inera.vcs_ref` is empty, so the image's revision is not recorded and the row names the checkout |
| intygstjanst | checkout `8016dba73` (2026-10-06), `v4.3.0.13-2-g8016dba73`; image `localhost/intyg/intygstjanst:built`, created 2026-09-25, before that checkout's commit, and its `se.inera.vcs_ref` is empty, so the image's revision is not recorded |
| intyg-proxy-service | as in `fake-login`: checkout `9ffecefd`, tag `v1.2.0.6`; image `localhost/intyg/intyg-proxy-service:built`, created 2026-09-17, revision not recorded |
| `ts-diabetes-create/certificate-service.json` | 2 expectations: `/api/certificatetypeinfo/ts-diabetes/exists` and `/testability/certificate/types/ts-diabetes` |
| `ts-diabetes-create/intyg-proxy-service.json` | 2 expectations: `/api/v1/credentialinformation` and `/api/v1/person` |
| `ts-diabetes-create`, intygstjanst | recorded nothing, so no fixture |
| `ts-diabetes-sign/certificate-service.json` | 1 expectation: `/api/certificate/${certificateId}/exists`, recorded 5 times |
| `ts-diabetes-sign/intygstjanst.json` | 5 expectations: `internalapi/intygInfo/${certificateId}` 404 once, then 200; `list-possible-receivers/v1.0` and `list-approved-receivers/v1.0`, 3 times each, and `register-certificate-se/v3.0` once, each matched on its path |
| `ts-diabetes-sign/intyg-proxy-service.json` | 2 expectations: `/api/v1/person`, recorded 47 times, and `/api/v2/healthcareunit` |
| Normalisation | `normalise.jq`; the sign part with `--arg certificateId a35fcf11-107b-4b54-afea-0cf22100e606` |
| Substitutions | `${certificateId}`, the id Webcert minted at the create, in the sign part's paths and in `intygInfo`'s answer; `TsDiabetesSignIT` fills it with the id its create gave. The SOAP requests' bodies, which carry it and the time of the sign, are not matched |

## ts-diabetes-print

The third part of the ts-diabetes scenario, on the session of `ts-diabetes-create` and
`ts-diabetes-sign`, after both were run, not exported: `GET /moduleapi/intyg/ts-diabetes/{id}/pdf`
of the signed 4.2 certificate, which Webcert reads from intygstjanst, with the patient from
intyg-proxy-service, and prints through certificate-print-service's general print, since devops/dev's
`certificateprintservice.tstrk1031.v4_2.active.from` has passed. Loaded by `TsDiabetesSignIT`'s
print case after the sign part, for its certificate.

| What | Value |
|---|---|
| Captured | 2026-11-11, certificate id `09a6d465-a42e-4b14-b8af-744bc37d7a75`; the print answered 200, `Content-Type: application/pdf`, 90076 bytes starting `%PDF-`, the PDF certificate-print-service answered, decoded once |
| Webcert | this checkout under bootRun, with `common` `4.5.0-SNAPSHOT` from the local Maven repository, installed 2026-11-03 |
| certificate-service | checkout `d74a355d` (2026-11-01), `v1.2.0.92`; image `docker.drift.inera.se/intyg/certificate-service:latest`, created 2026-11-01, whose `se.inera.vcs_ref` `d74a355d86655f22ccb3cf275d3aec368d87fb71` is the checkout's |
| intygstjanst | checkout `6cd437746` (2026-11-03), `v4.3.0.15-3-g6cd437746`; image `docker.drift.inera.se/intyg/intygstjanst:latest`, created 2026-11-04, whose `se.inera.vcs_ref` is `308d1e08c69815f573fed5f358a26e493d4989f9`, not the checkout's, so the image's revision is the one captured |
| intyg-proxy-service | checkout `8ae7910e` (2026-10-29), `v1.2.0.8`; image `docker.drift.inera.se/intyg/intyg-proxy-service:latest`, created 2026-10-29, whose `se.inera.vcs_ref` `8ae7910eeaf5cd55ed3e1ae7d1d0865d58a6ab4b` is the checkout's |
| certificate-print-service | checkout `85d620bd` (2026-11-06), `v2.1.0.15`; image `docker.drift.inera.se/intyg/certificate-print-service:latest`, created 2026-11-06, whose `se.inera.vcs_ref` `85d620bd307d85852606ea526024db8af9fa9d65` is the checkout's |
| `ts-diabetes-print/certificate-service.json` | 1 expectation: `/api/certificate/${certificateId}/exists`, answering `{"exists":false}` |
| `ts-diabetes-print/intygstjanst.json` | 2 expectations, each matched on its path: `get-certificate-se/v2.0`, answering the signed certificate, and `list-relations-for-certificate/v1.0` |
| `ts-diabetes-print/intyg-proxy-service.json` | 1 expectation: `/api/v1/person`, recorded 5 times, the same request as `ts-diabetes-sign`'s |
| `ts-diabetes-print/certificate-print-service.json` | 1 expectation: `POST /api/print/general`, matched on its `metadata.typeId` `TSTRK1031` and `metadata.version` `4.2` alone, answering the general print's JSON, whose `pdfData` is the PDF base64-encoded once. The request it recorded had 6 categories (questions 1, 1, 7, 8, 2, 2), 31 answered values, `metadata.version` `4.2`, `recipientName` `Transportstyrelsen`, `signingDate` `2026-11-11` and no `watermarkText` |
| Normalisation | `normalise.jq` with `--arg certificateId 09a6d465-a42e-4b14-b8af-744bc37d7a75`; the general print request is matched on its `metadata.typeId` and `metadata.version` alone, and the SOAP requests keep no body |
| Substitutions | `${certificateId}`, the id Webcert minted at the create, in certificate-service's path and in both of intygstjanst's answers; `TsDiabetesSignIT` fills it with the id its create gave. The general print request's id and signing date are not matched, and the PDF, which certificate-print-service rendered with the captured id, is answered as captured |

## fk7804

`Fk7804SignIT`'s scenario, after a fake login as in `fake-login` that it does not record:
testability's `POST /testability/certificate` of `fk7804` 2.0 for patient `191212121212`,
`UNSIGNED`, `fillType` `MAXIMAL`, which creates the draft in certificate-service;
`GET /api/certificate/{id}`, `POST /api/certificate/{id}/sign` with what the read gave, fake
signing, and `GET /api/certificate/{id}` again. Loaded once by `Fk7804SignIT`, before the create.

| What | Value |
|---|---|
| Captured | 2026-10-16, certificate id `c9d0e61d-8da0-444d-81a2-b545efdbe835`, the id the fixture answers the create with and answers for after it |
| certificate-service | as in `ts-diabetes-create`: checkout `11e23de3` (2026-09-25), `v1.2.0.76-5-g11e23de3`; image `localhost/intyg/certificate-service:built`, created 2026-09-28, revision not recorded |
| intyg-proxy-service | as in `fake-login`: checkout `9ffecefd`, tag `v1.2.0.6`; image `localhost/intyg/intyg-proxy-service:built`, created 2026-09-17, revision not recorded |
| `fk7804/certificate-service.json` | 10 expectations: `/api/certificatetypeinfo/fk7804/exists`, `/testability/certificate/types/fk7804` and `/testability/certificate`, then on the id `exists` (recorded 5 times), `/xml`, `/sign/1`, `/internalapi/certificate/{id}/xml`, `/internalapi/message/{id}`, and `POST /api/certificate/{id}` answering the draft once, then the signed certificate |
| `fk7804/intyg-proxy-service.json` | 2 expectations: `/api/v1/credentialinformation`, recorded twice, and `/api/v1/person`, recorded 5 times |
| intygstjanst | recorded nothing, so no fixture: certificate-service registers the certificate with it |
| Normalisation | `normalise.jq`, with no `--arg certificateId`; the sign request `/sign/1` is matched without its `signatureXml`, on its other fields |
| Substitutions | none: certificate-service mints the id, and the fixture's answer to the create gives the captured one, so it is the same in every run and kept. It is also inside base64, in the `/xml` answer, where no substitution reaches |

## fk7804-launch-djupintegration and fk7804-launch-normal

One scenario in two parts, `JournalLaunchIT`'s certificate-service launches, one part per origin.
An FK7804 2.0 for patient `191212121212`, written by DRAA at Alfa Psykiatricentrum (ALPC), `SIGNED`
and sent, `fillType` `MAXIMAL`, with one `OVRIGT` question from FK: "Hur har arbetsförmågan
utvecklats sedan intyget skrevs?". certificate-service's own testability created it through the
recording proxy, and that create is not recorded. Each part follows a fake login that it does not
record. `fk7804-launch-djupintegration`: DJUPINTEGRATION at ALPC, the form `POST /visa/intyg/{id}`
with `enhet` ALPC, then `GET /api/certificate/{id}`, `/api/certificate/{id}/events` and
`/api/question/{id}`. `fk7804-launch-normal`: NORMAL at Alfa Medicincentrum (ALMC),
`GET /webcert/web/user/launch/certificate/{id}/questions`, then the same three reads. Loaded by
`JournalLaunchIT`, each case the part of its own origin only. A request sent as from the other
origin finds no answer in the part; the MockServer keeps every expectation loaded in the JVM, so
after the other origin's case it finds that case's part.

| What | Value |
|---|---|
| Captured | 2026-10-23, certificate id `216ef2da-96d3-4df9-9097-de58ed010b0b`. The create's answer had `metadata.typeVersion` `2.0`, the one fk7804 model at certificate-service's revision (`CertificateModelFactoryFK7804.java:98`), `metadata.sent` `true`, and the links `QUESTIONS` and no `QUESTIONS_NOT_AVAILABLE`. A first capture the same day, of a certificate signed and not sent, was replaced: its page showed no question |
| Webcert | this checkout under bootRun, with `-DcommonVersion=4.5.0.1`, because `common` `4.5.0-SNAPSHOT` could not be resolved (`capture.md` step 3) |
| certificate-service | checkout `bb4bbeeb` (2026-10-07), `v1.2.0.88-2-gbb4bbeeb`; image `docker.drift.inera.se/intyg/certificate-service:latest`, created 2026-10-07, whose `se.inera.vcs_ref` `bb4bbeebb3d37926530b8523c01e6d2aa3440582` is the checkout's |
| intygstjanst | checkout `73110829c` (2026-10-09), `v4.3.0.13-2-g73110829c`; image `docker.drift.inera.se/intyg/intygstjanst:latest`, created 2026-10-09, whose `se.inera.vcs_ref` `73110829c5b424550465f23a08c122136422b47b` is the checkout's |
| intyg-proxy-service | checkout `5eafc83e` (2026-10-14), `v1.2.0.6-2-g5eafc83e`; image `docker.drift.inera.se/intyg/intyg-proxy-service:latest`, created 2026-10-14, whose `se.inera.vcs_ref` `5eafc83e2b544f55e736e731fdfcef7ae1d50f46` is the checkout's |
| `fk7804-launch-djupintegration/certificate-service.json` | 4 expectations, each answering any number of times, on the id: `GET exists`, recorded 4 times; `POST /api/certificate/{id}`, recorded 3 times; `POST /api/certificate/{id}/events` and `POST /api/message/{id}`, once each. The three `POST`s are matched on a body with unit ALPC and `user.accessScope` `WITHIN_CARE_PROVIDER`, and `responsibleHospName: ""` |
| `fk7804-launch-djupintegration/intyg-proxy-service.json` | 1 expectation: `/api/v1/person`, recorded twice |
| `fk7804-launch-normal/certificate-service.json` | 5 expectations, each answering any number of times, on the id: `GET exists`, recorded 4 times; `POST /internalapi/certificate/{id}`, the launch's issuing unit, once; `POST /api/certificate/{id}`, recorded twice; `POST /api/certificate/{id}/events` and `POST /api/message/{id}`, once each. The last three are matched on a body with unit ALPC and `user.accessScope` `WITHIN_CARE_UNIT` |
| `fk7804-launch-normal/intyg-proxy-service.json` | 1 expectation: `/api/v1/person`, recorded twice |
| intygstjanst | recorded nothing in either part, so no fixture |
| Normalisation | `normalise.jq` of each part's recording alone, with no `--arg certificateId` |
| Substitutions | none. certificate-service minted the id, and the test launches the captured one, so it is the same in every run and kept |

## fk7804-draft

`CertificatePageIT`'s certificate-service drafts, as DRAA at Alfa Psykiatricentrum (ALPC), origin
`NORMAL`: two FK7804 2.0 drafts for patient `191212121212`, created by testability's
`POST /testability/certificate`, each after a fake login that is not recorded, and each opened on its
certificate page in Chromium after a fake login there that is not recorded either. The `EMPTY` draft's
page reads it and asks for its events and its validation. The `MAXIMAL` draft's page does the same,
then on a click on "Signera intyget" saves it (`PUT`), signs it with fake signing, and asks for its
events again. Four parts, recorded in that order: each draft's create, then its page. Loaded by
`BrowserTestSupport` once per JVM, before the JVM's first create of an FK7804 draft.

| What | Value |
|---|---|
| Captured | 2026-10-25, the `EMPTY` draft `dfedfd60-bc20-42d2-bd07-32d76b3fa88f` and the `MAXIMAL` draft `3fc53039-dea1-4988-8d17-a942bcf8e551`, the ids the fixture answers the two creates with, told apart by their `fillType` |
| Webcert | this checkout under bootRun, with `-DcommonVersion=4.5.0.1`, as in `fk7804-launch-djupintegration` |
| certificate-service | as in `fk7804-launch-djupintegration`: checkout `bb4bbeeb` (2026-10-07), `v1.2.0.88-2-gbb4bbeeb`; image `docker.drift.inera.se/intyg/certificate-service:latest`, created 2026-10-07, whose `se.inera.vcs_ref` `bb4bbeebb3d37926530b8523c01e6d2aa3440582` is the checkout's |
| intygstjanst | as in `fk7804-launch-djupintegration`: checkout `73110829c`, image `docker.drift.inera.se/intyg/intygstjanst:latest` of the checkout's revision. It recorded nothing in any part, so no fixture |
| intyg-proxy-service | as in `fake-login-nurse`: checkout `5eafc83e`, image `docker.drift.inera.se/intyg/intyg-proxy-service:latest` of the checkout's revision |
| `fk7804-draft/certificate-service.json` | 19 expectations, each answering any number of times unless named. `/api/certificatetypeinfo/fk7804/exists` and `/testability/certificate/types/fk7804`, recorded twice each, and `/testability/certificate` once per draft. On the empty draft: `GET exists`, recorded 3 times; `POST /api/certificate/{id}`, `/events` and `/validate`, whose answer has 7 validation errors. On the filled draft: `GET exists`, recorded 8 times; `POST /api/certificate/{id}`, answering the draft once, then the signed certificate; `/events`, answering once with the draft's events, then with the signed certificate's; `/validate`, with no validation error; the `PUT` save; `/xml`; and `/sign/2`, the version after the save. The `POST`s and the `PUT` on an id are matched on a body with user DRAA, unit ALPC and `user.accessScope` `WITHIN_CARE_UNIT`. And `POST /api/unit/certificates/statistics` for DRAA's units, answering ALPC's `draftCount` 3 once, then 4 |
| `fk7804-draft/intyg-proxy-service.json` | 3 expectations: `/api/v1/credentialinformation` for DRAA, recorded 4 times; `/api/v1/person`, recorded 11 times; and `/api/v1/persons` for `194011306125` and `194111299055`, recorded 4 times, neither of them the drafts' patient |
| Normalisation | `normalise.jq` of each service's four part recordings, merged whole with `jq -s add` in the order recorded, with no `--arg certificateId`; the sign request `/sign/2` is matched without its `signatureXml`, on its other fields |
| Substitutions | none: certificate-service mints the ids, and the fixture's answers to the creates give the captured ones, so they are the same in every run and kept |
| What else it answers | DRAA's `POST /api/unit/certificates/statistics` carries no certificate id, only DRAA as the user and the care provider's 11 units, so once the scenario is loaded it answers every later request in the JVM with that body, whichever test sends it: ALPC's `draftCount` 3 the first time, 4 after |

## lists

`ListPagesIT`'s list pages at Alfa Psykiatricentrum (ALPC), origin `NORMAL`, each opened in
Chromium after a fake login there that is not recorded. Three parts, recorded in this order:
`draft-list`, DRAA's ts-diabetes 4.2 `MAXIMAL` draft for patient `191212121212`, made by
testability as `BrowserTestSupport.createDraft` makes it and not recorded, on `/list/draft`, opened
from `/` through the menu link "Ej signerade utkast", with no other Webcert certificate at ALPC;
`signed-list`, DRAA's `/list/certificate`; `admin-start`, the care administrator VAAA's `/`, which
sends her to `/list/unhandledcertificates`, then her `/list/certificate`, which sends her to
`/error`. Loaded by `BrowserTestSupport` once per JVM, before a list case's first navigation.

| What | Value |
|---|---|
| Captured | 2026-10-26. The draft list showed the ts-diabetes draft and certificate-service's `EMPTY` FK7804 draft `dfedfd60-bc20-42d2-bd07-32d76b3fa88f` of `fk7804-draft`; the signed list certificate-service's signed FK7804s `00586eac-1c70-4f74-bf46-f2b48e862752`, `216ef2da-96d3-4df9-9097-de58ed010b0b` and `3fc53039-dea1-4988-8d17-a942bcf8e551`, signed by earlier captures, so none was signed in the part; her start page two questions from Försäkringskassan, on `00586eac…` and `216ef2da…` |
| Webcert | this checkout under bootRun, with `-DcommonVersion=4.5.0.1`, as in `fk7804-launch-djupintegration` |
| certificate-service | as in `fk7804-launch-djupintegration`: checkout `bb4bbeeb` (2026-10-07), `v1.2.0.88-2-gbb4bbeeb`; image `docker.drift.inera.se/intyg/certificate-service:latest`, created 2026-10-07, whose `se.inera.vcs_ref` `bb4bbeebb3d37926530b8523c01e6d2aa3440582` is the checkout's |
| intygstjanst | as in `fk7804-launch-djupintegration`: checkout `73110829c` (2026-10-09), `v4.3.0.13-2-g73110829c`; image `docker.drift.inera.se/intyg/intygstjanst:latest`, created 2026-10-09, whose `se.inera.vcs_ref` `73110829c5b424550465f23a08c122136422b47b` is the checkout's |
| intyg-proxy-service | as in `fake-login-nurse`: checkout `5eafc83e` (2026-10-14), `v1.2.0.6-2-g5eafc83e`; image `docker.drift.inera.se/intyg/intyg-proxy-service:latest`, created 2026-10-14, whose `se.inera.vcs_ref` `5eafc83e2b544f55e736e731fdfcef7ae1d50f46` is the checkout's |
| `lists/certificate-service.json` | 7 expectations, each answering any number of times. `POST /api/unit/certificates` twice, matched without the date floor on DRAA at ALPC: `statuses` `UNSIGNED`, the draft list's, answering the `EMPTY` FK7804 draft, and `SIGNED`, the signed list's, answering the three signed FK7804s. `POST /api/unit/certificates/info`, the draft list's config, for DRAA. `POST /api/unit/messages`, matched without the date floor on VAAA at ALPC, answering the two questions. `POST /api/unit/certificates/statistics` three times: DRAA and his care provider's 11 units, recorded twice, answering ALPC's `draftCount` 3 and `unhandledMessageCount` 2; VAAA and the 11 units, recorded twice; VAAA and ALPC's 3 units, once |
| `lists/intygstjanst.json` | 1 expectation: `POST /inera-certificate/internalapi/certificatelist/certificates/doctor`, matched without the date floor on DRAA, answering an empty list |
| `lists/intyg-proxy-service.json` | 5 expectations: `/api/v1/person` for `191212121212`, recorded 5 times; `/api/v1/persons` for `191212121212` alone, once, for `194011306125` and `194111299055`, 7 times, and for the three, once; and `/api/v1/unit` for the care provider `TSTNMT2321000156-ALFA`, once |
| Normalisation | `normalise.jq` of each service's three part recordings, merged whole with `jq -s add` in the order recorded, with no `--arg certificateId`; the list requests' date floors, `certificatesQueryCriteria.from`, `messagesQueryCriteria.sentDateFrom` and `fromDate`, are dropped and those requests matched on their other fields (`capture.md` step 6) |
| Substitutions | none: the requests carry no id of a certificate Webcert created |
| What else it answers | DRAA's statistics request is the same as `fk7804-draft`'s, which answers ALPC's `draftCount` 3 once, then 4: whichever scenario is loaded first answers it. The batch lookups for `194011306125` and `194111299055` are of DRAA's drafts at other units in the devops MySQL, which the suite's MySQL does not hold; the suite sends the lookup for `191212121212` alone while a list case's draft is ALPC's only one |

## create

`CreatePageIT`'s patient search and create page as DRAA at Alfa Psykiatricentrum (ALPC), origin
`NORMAL`, in one part, `search-create`, opened in Chromium after a fake login that is not recorded:
`/search`, `19121212-1212` typed, "Sök", the create page `/create/{id}` until its type list and
its earlier certificates have answered, then the ts-diabetes row's "Skapa intyg" until the new
draft's `/certificate/{id}`, with the page's calls on that id refused, so that no recorded request
carries it. Loaded by `BrowserTestSupport` once per JVM, before a create case's first navigation.

| What | Value |
|---|---|
| Captured | 2026-10-26. Webcert's MySQL held no certificate at ALPC. The create made the ts-diabetes draft `c066c2b2-e9e2-44ca-a733-7a7f08999cc4`, deleted after the export; it is in no recorded request. The create page showed 22 types, certificate-service's 16 and Webcert's own, and under "Tidigare intyg" 6 FK7804s from certificate-service made by earlier captures: `00586eac…`, `216ef2da…` and `3fc53039…` signed, `034c78c4…`, `580ada9e…` and `dfedfd60…` drafts |
| Webcert | this checkout under bootRun, with `-DcommonVersion=4.5.0.1`, as in `fk7804-launch-djupintegration` |
| certificate-service | as in `lists`: checkout `bb4bbeeb` (2026-10-07), `v1.2.0.88-2-gbb4bbeeb`; image `docker.drift.inera.se/intyg/certificate-service:latest`, created 2026-10-07, whose `se.inera.vcs_ref` `bb4bbeebb3d37926530b8523c01e6d2aa3440582` is the checkout's |
| intygstjanst | as in `lists`: checkout `73110829c` (2026-10-09), `v4.3.0.13-2-g73110829c`; image `docker.drift.inera.se/intyg/intygstjanst:latest`, created 2026-10-09, whose `se.inera.vcs_ref` `73110829c5b424550465f23a08c122136422b47b` is the checkout's |
| intyg-proxy-service | as in `lists`: checkout `5eafc83e` (2026-10-14), `v1.2.0.6-2-g5eafc83e`; image `docker.drift.inera.se/intyg/intyg-proxy-service:latest`, created 2026-10-14, whose `se.inera.vcs_ref` `5eafc83e2b544f55e736e731fdfcef7ae1d50f46` is the checkout's |
| `create/certificate-service.json` | 4 expectations, each answering any number of times. `POST /api/certificatetypeinfo` for DRAA at ALPC and the patient, answering 16 types, `fk7804` "Läkarintyg för sjukpenning" among them with no confirmation modal, and no `ts-diabetes`. `POST /api/patient/certificates` for DRAA at ALPC and the patient, answering the 6 FK7804s. `POST /api/unit/certificates/statistics` for DRAA and his care provider's 11 units, recorded twice, answering ALPC's `draftCount` 3 and `unhandledMessageCount` 2. `GET /api/certificatetypeinfo/ts-diabetes/exists`, answering `certificateModelId` `null`, as in `ts-diabetes-create` |
| `create/intygstjanst.json` | 1 expectation: `list-certificates-for-care/v3.0`, matched on its path, answering an empty `intygsLista` |
| `create/intyg-proxy-service.json` | 4 expectations: `/api/v1/person` for `191212121212`, recorded 29 times; `/api/v1/persons` for `194011306125` and `194111299055`, 3 times, and for the three, once; and `/api/v1/unit` for the care provider `TSTNMT2321000156-ALFA`, once |
| Normalisation | `normalise.jq` of the part's recording alone, with no `--arg certificateId`; no request body carries a date, a time or an id of a certificate |
| Substitutions | none: the page's calls on the draft's id were refused, so no recorded request carries it |
| What else it answers | DRAA's statistics request is the same as `lists`' and `fk7804-draft`'s: whichever scenario is loaded first answers it. The type list and the earlier certificates are matched on their whole body, DRAA at ALPC and the patient as PU answered it. The batch lookups for `194011306125` and `194111299055` are of DRAA's drafts at other units in the devops MySQL, as in `lists` |
