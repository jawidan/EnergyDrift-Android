# Branch: android/retrofit-2.11.0

- **Library under test:** Retrofit + OkHttp
- **Versions:** Retrofit `2.11.0` + OkHttp `4.12.0` (Retrofit 2.11.0's default transitive OkHttp version; pinned explicitly in `gradle/libs.versions.toml` rather than left to transitive resolution).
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

None required. Same OkHttp major version (4.12.0) as `android/retrofit-2.10.0`, so the scenario code is unchanged apart from the version bump.
