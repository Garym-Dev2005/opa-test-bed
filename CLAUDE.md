# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Test bed for evaluating Open Policy Agent (OPA) in a microservices setup. Currently contains one service, `access-policy-management` (Kotlin, Spring Boot 4, Java 21 toolchain), which is meant to manage OPA policies. Only the persistence layer exists so far (`Policy` entity, `PolicyRepository`, Liquibase schema) — no controllers yet.

## Commands

The Gradle build lives under `java/` (multi-project; the root `java/build.gradle.kts` only sets group/version, the service config is in `java/access-policy-management/build.gradle.kts`). Run from `java/`:

```
./gradlew build                                              # compile + test everything
./gradlew :access-policy-management:test                     # all tests
./gradlew :access-policy-management:test --tests '*PolicyRepositoryTests'                  # one class
./gradlew :access-policy-management:test --tests '*PolicyRepositoryTests.<method name>'    # one test
./gradlew :access-policy-management:bootRun                  # run the service (H2 console enabled)
```

Tests also write Spring REST Docs snippets to `build/generated-snippets`, and `asciidoctor` depends on `test`.

## Architecture notes

- **Schema is owned by Liquibase, not Hibernate.** `spring.jpa.hibernate.ddl-auto=validate`, so any entity change needs a new changeset under `src/main/resources/db/changelog/changes/` registered in `db.changelog-master.yaml`. Entity and schema must match or startup fails.
- **DB-specific defaults.** The `policies.roles` JSON column default is set in separate changesets gated by `dbms: h2` and `dbms: postgresql` (the syntax differs). Add both when changing JSON defaults. H2 is the runtime DB for now; PostgreSQL is anticipated.
- **Defaults duplicated in code and DB.** The deny-all Rego (`Policy.DENY_ALL_REGO`) is mirrored in the Liquibase default for `rego`; keep them in sync (a test checks DB defaults apply when columns are omitted).
- `Policy.roles` is a JSON column mapped as a `String` via `@JdbcTypeCode(SqlTypes.JSON)`. IDs are UUIDv7 (`@UuidGenerator`), timestamps via Hibernate `@CreationTimestamp`/`@UpdateTimestamp`.
- Spring Security is on the classpath (secured by default once endpoints are added). Kotlin `allopen`/`jpa` plugins are applied via `plugin.spring` / `plugin.jpa`.

## Communication & Tone
- **Be terse:** Lead directly with the answer, code, or action. Max 1–3 sentences for explanations unless asked for detail.
- **No fluff:** Never restate my prompt, narrate your steps ("Let me check..."), summarize changes at the end, or offer further help.
- **No validation:** Do not praise, affirm, or validate my ideas ("Great catch," "Good idea," "You're right"). Treat my inputs as neutral directives or hypotheses.
- **Push back objectively:** If an approach has a flaw, edge case, or simpler alternative, state the issue in one direct sentence before acting.
