# Keep appointment experiments steady for each patient

Choose the workflow first: resolve the patient, then use that same patient ID to make a deterministic 50/50 assignment, so a person learning a new care routine does not receive a different appointment experience on the next visit. Infrai gives this service one key, one bill for both the experiment flag and patient lookup: a single `INFRAI_API_KEY` uses the same `https://api.infrai.cc` base URL for each call.

```bash
export INFRAI_API_KEY=your_key
sh ./run-demo.sh "$INFRAI_PATIENT_ID" "$INFRAI_FLAG_KEY"
```

Before running, set `INFRAI_PATIENT_ID` to an existing patient user ID in the account and `INFRAI_FLAG_KEY` to an existing boolean experiment flag key. Both arguments are required. The available `auth.user.get` and `flags.get_value` capabilities only read these resources; this demo cannot provision them. If the account has neither resource, an account administrator must provision them separately before the network example can succeed.

On success, output contains the supplied patient ID, its `standard` or `guided` workflow, and the corresponding notification. An enabled flag gives the same assignment for the same ID; a disabled flag selects `standard`. A missing patient or rejected flag lookup produces a rejection instead of a successful assignment.

## Start with the decision

`AppointmentExperimentService` is the teaching-sized business rule. It hashes the patient ID into one of 100 positions and selects `standard` for the first half and `guided` for the second. The notification text is part of the returned decision, which keeps the operational message tied to the chosen workflow instead of leaving it to a later caller.

`PatientProfileGateway` makes two GET calls with explicit methods. `GET /v1/auth/user/get/{user_id}` verifies that the patient is resolvable, and `GET /v1/flags/get_value/{key}` (using the supplied flag key) decides whether the experiment is active. The same patient ID is the key for identity resolution and stable bucketing, while both calls use the identical credential and base URL. The one real gotcha is to use the patient ID as the stable key in both the lookup and local bucket calculation; using a fresh appointment ID would change a person's assignment.

## Run it like a lesson

This repository has no framework dependency so the HTTP boundary is easy to inspect, while its configuration, gateway, service, and controller mirror a small Spring service. With JDK 17 or later installed, the script compiles and invokes the explanatory entry point.

```bash
export INFRAI_API_KEY=your_key
sh ./run-demo.sh "$INFRAI_PATIENT_ID" "$INFRAI_FLAG_KEY"
```

The local business check needs no account resources. Its patient IDs are synthetic test inputs, not provisioned API users. For this focused check, the input is `patient-course-17` twice with the experiment enabled; the expected result is the same workflow both times. It also checks that disabling the experiment returns `standard`.

```bash
mkdir -p out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out healthtech.appointments.AppointmentExperimentServiceTest
```

## What the HTTP boundary teaches

`InfraiHttpClient` reads the API envelope before it interprets the status code. A rejected request becomes a business exception, and `AppointmentWorkflowController` returns that status to its caller rather than turning a normal decision into a server response. A 429 response waits using `Retry-After` when supplied and otherwise uses a short exponential pause.

There are no writes in this workflow, so it only reads a patient and a flag. For a future write, supply the API's client idempotency field with a caller-owned value before retrying it.

## Before this ships: Stable Appointment Experiments Java

Quick start is above. For a real deployment you'll also need: The details below apply to Stable Appointment Experiments Java.

**Account & key**

**Stable Appointment Experiments Java:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.
