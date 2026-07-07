# TriApply ATS

TriApply ATS is the private application tracking API and reviewer service for
The Triangle. The public `triapply-portal` submits applications to this service;
this project owns authoritative validation, persistence, private uploads,
reviewer authentication, and application workflow state.

## Current API

```text
GET  /health
POST /api/v1/applications
```

The application endpoint accepts multipart submissions from `triapply-portal`.
Each accepted submission is written under the configured private storage root as
`applications/<id>/submission.edn`, with uploaded files copied into that
application's `uploads/` directory. Stored uploads are not served as static
resources.

## Development

```sh
lein test
lein run
```

The server uses `PORT` when set and otherwise listens on port `4322`.

Set `TRIAPPLY_ATS_STORAGE_ROOT` to choose where submissions are stored. The
default is `var/triapply-ats` relative to the process working directory.

Build a standalone deployment artifact:

```sh
lein uberjar
```
