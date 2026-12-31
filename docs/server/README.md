# Proov Server API Spec

Two sources, each for its own part:

- **Contract and deployment:** the dev server OpenAPI document (`/v3/api-docs` on the dev host). Paths, fields, types, nullability, and whether an endpoint or field is deployed come from here. Implement an endpoint or read a field only when it is in this document.
- **Behavior:** the Notion **API 명세서** database under "proov 서버". Error codes, rules, and screen meaning come from here, because OpenAPI does not carry them. Notion marks fields from unmerged server PRs as "PR #nn"; trust OpenAPI for whether they exist.

When the two disagree, implement what OpenAPI says and record the mismatch under "Open with the server team" in the feature document. This directory copies only the contract the app implements, one document per feature.

Paths are written without the host. The host comes from `base.url` in `local.properties` and never appears in docs or code.

| Feature | Document |
| --- | --- |
| Login, sign-up, token refresh, logout, nickname | [auth.md](auth.md) |
| Crew (server: group) list (paged), create, invitation, join, detail, invite code, leave preview, end, leave, kick | [crew.md](crew.md) |
| Promise create, update, delete; verification register, lists, detail | [promise.md](promise.md) |
| Cheer a promise or verification, received cheers | [cheer.md](cheer.md) |
| Home onboarding step, today's promises, today's verification, calendar, average achievement | [home.md](home.md) |
| My info, nickname change, verification streak | [user.md](user.md) |

## Envelope

Success:

```json
{ "status": 200, "code": "OK", "message": "요청에 성공했습니다.", "data": {} }
```

`201` uses `code: "CREATED"`. An endpoint with no result returns `data: null`.

Failure:

```json
{ "status": 400, "code": "INVALID_INPUT", "message": "입력값이 올바르지 않습니다.", "errors": { "idToken": "must not be blank" } }
```

`errors` is omitted when empty. Extra failure data, when present, is in `data`. The app maps failures as described in [error-handling](../architecture/error-handling.md).

## Common errors

| Status | code | Meaning | App handling |
| --- | --- | --- | --- |
| 400 | `INVALID_INPUT` | Invalid input | `Api` |
| 401 | `UNAUTHORIZED` | Authentication required | `Unauthorized` |
| 401 | `EXPIRED_TOKEN` | Access token expired | Bearer plugin refreshes and retries |
| 401 | `INVALID_TOKEN` | Invalid token | Session expired, back to login |
| 403 | `FORBIDDEN` | No permission | `Api` |
| 404 | `RESOURCE_NOT_FOUND` | Path or resource not found | `Api` |
| 405 | `METHOD_NOT_ALLOWED` | Wrong HTTP method | `Api` |
| 406 | (no body) | Accept header error | `Unknown` |
| 413 | `PAYLOAD_TOO_LARGE` | Request too large | `Api` |
| 415 | `UNSUPPORTED_MEDIA_TYPE` | Wrong Content-Type | `Api` |
| 500 | `INTERNAL_SERVER_ERROR` | Server error | `Api` |
| 503 | `SERVICE_UNAVAILABLE` | Temporary failure | `GET` retried; others `Api` |
