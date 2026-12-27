# opa-test-bed
Project to test out what using OPA would look like with microservices

## Testing the bundle endpoint

The database starts empty, so seed one policy when starting the service. From `java/`:

```bash
echo "insert into policy (id, service, revision) values (random_uuid(), 'orders', random_uuid());" > /tmp/seed.sql

./gradlew :access-policy-management:bootRun \
  --args="--spring.sql.init.mode=always --spring.sql.init.data-locations=file:/tmp/seed.sql"
```

Then, in another terminal:

```bash
# Print the headers and the unpacked bundle
curl -sS -D - -u opa:opa-secret http://localhost:8080/bundles/orders -o /tmp/bundle.tar.gz && tar -xzvOf /tmp/bundle.tar.gz

# Expect 304: replace <etag> with the ETag above, keeping the double quotes
curl -i -u opa:opa-secret -H 'If-None-Match: "<etag>"' http://localhost:8080/bundles/orders
```

Delete `/tmp/seed.sql` and `/tmp/bundle.tar.gz` when done. The credentials are hardcoded for local testing only.

## Running OPA against the service

Requires `opa` on the PATH. With the service running and a policy seeded (see above), from the repository root:

```bash
# Start OPA on localhost:8181, polling the bundle for "orders"
./opa/run-opa.sh orders
```

In another terminal:

```bash
# Evaluate data.authz.allow; the seeded policy returns {"result":false}
./opa/eval.sh

# Pass an input document and, optionally, a different rule path
./opa/eval.sh '{"user":"alice","action":"read"}' authz/allow

# Show the roles loaded from the bundle
./opa/eval.sh '{}' roles
```

`run-opa.sh` reads `APM_URL`, `APM_USER`, `APM_PASSWORD` and `OPA_ADDR`; `eval.sh` reads `OPA_URL`.

## Updating a policy

`PUT /policies/{service}` takes `{"rego": "...", "roles": {...}}` and updates the service's existing policy. It returns 404 if there is none, so seed one first (see above).

```bash
# Make "orders" allow everything (also resets its roles)
./opa/allow-all.sh orders

# After OPA's next poll (up to 30 seconds), this returns {"result":true}
./opa/eval.sh
```
