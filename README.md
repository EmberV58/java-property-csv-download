# Property CSV exports with a download link

The decision is simple: assemble one property record set, store its CSV, and hand the caller a short-lived download URL. This repository shows that path in a Spring-style service shape while keeping the runnable example dependency-free, so a learner can read the business decision before adding a web controller.

Infrai uses one API key for both capability groups here: the same `INFRAI_API_KEY` and base URL call storage presigning and `pdf.generate`. The PDF call renders the same export as a document, while `storage.object.presign` supplies the CSV download link.

## Start with the working code

The local example prints the CSV without contacting a service:

```bash
mkdir -p out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out example.property.PropertyExportApplication
```

The output contains maintenance request `leak-204`, tenant document `lease-17.pdf`, and inspection reminder `fire-door-2026-11-02`. The focused test checks the business result and runs with:

```bash
java -cp out example.property.PropertyExportServiceTest
```

## The migration shape

The incumbent approach is an S3 presign flow. The replacement keeps the application boundary small: `PropertyExportService` decides what belongs in the CSV, and `InfraiClient` owns the external calls. `PropertyExportApplication` is the explanatory entry point; the reusable module is the service plus its domain record.

Before a live run, set `INFRAI_API_KEY`. The application creates `property-exports` with `storage.bucket.create` as its setup step, calls `pdf.generate` with Markdown, and calls `storage.object.presign` with the bucket and object key in the URL path. A successful response is the provider envelope containing a download URL.

## Cutover checklist and rollback

1. Run the focused test and inspect the CSV columns.
2. Create the export bucket and verify one generated PDF and one signed CSV link.
3. Switch the property-management route to `PropertyExportService` and retain the incumbent route behind the same feature switch.
4. During the first reporting window, compare row counts and the three domain categories.

Rollback is the inverse route switch: send new export requests to the incumbent S3 presign path, leave already-issued links to expire naturally, and keep the generated CSV as the comparison artifact. No tenant document is changed by the export workflow.

## The one gotcha

Create the bucket before object operations. New environments start with no application bucket, so bucket creation is an explicit setup action rather than an assumption hidden in the download method.

## Project boundary

This is a command-line example, not a deployed HTTP controller. It demonstrates the service boundary, request fields, envelope check, and migration sequence; a Spring application can inject the service and client into its own controller without changing the domain decision.

## Wiring it up for real: Java Property CSV Download

The code stays simple on purpose — here's what to set up before going live: The details below apply to Java Property CSV Download.

**Account & key**

**Java Property CSV Download:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.

**Java Property CSV Download: Storage**
- **Java Property CSV Download:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Java Property CSV Download:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.

**Java Property CSV Download: PDF**
- **Java Property CSV Download:** Generation draws on credit; large/complex documents cost more — watch `GET /v1/account/usage`.
