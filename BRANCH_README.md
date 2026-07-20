# Branch: android/retrofit-2.9.0

- **Library under test:** Retrofit + OkHttp
- **Versions:** Retrofit `2.9.0` + OkHttp `3.14.9` (Retrofit 2.9.0's default transitive OkHttp version; pinned explicitly in `gradle/libs.versions.toml` rather than left to transitive resolution).
- **Category:** `networking`

## Scenarios

- `idle_baseline` (all branches)
- `sequential_get_small` — 50 sequential GETs of `/json/small`
- `sequential_get_large` — 10 sequential GETs of `/json/large`
- `post_batch` — 50 sequential POSTs to `/post`, 1 KB JSON body
- `concurrent_get` — 20 concurrent GETs of `/json/standard`
- `image_download` — 10 sequential downloads of `/image/medium`

All requests disable HTTP caching (`OkHttpClient.cache(null)` + `Cache-Control: no-cache` request header) so every call hits the mock server.

## Workarounds

None required for this version pairing.
