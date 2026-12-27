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
