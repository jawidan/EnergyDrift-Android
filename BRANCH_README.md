# Branch: android/glide-4.16.0

- **Library under test:** Glide
- **Versions:** Glide `4.16.0` (+ `compiler` annotation processor at the same version, run via `kotlin-kapt`)
- **Category:** `image_loading`

## Scenarios

- `idle_baseline` (all branches)
- `cold_load` — 20 sequential loads (mixed small/medium/large) into a 300x300 target, memory + disk cache cleared beforehand
- `warm_load` — same 20 images, cache pre-warmed in `setUp()` so `run()` measures cache-hit performance
- `concurrent_load` — same 20 images, all `submit()` calls enqueued before any `get()` so loads run concurrently on Glide's own executors
- `large_images` — 5 sequential loads of `/image/large`

`bytesTransferred` is accounted from the mock server's known deterministic payload sizes per endpoint (51,200 / 204,800 / 1,048,576 bytes), since Glide's high-level `submit().get()` API does not expose actual downloaded byte counts.

## Workarounds

- Added the `kotlin-kapt` Gradle plugin and `kapt(libs.glide.compiler)` dependency so the pinned Glide annotation processor runs against Kotlin sources.
- Added a no-op `EnergyDriftGlideModule` (`@GlideModule` / `AppGlideModule`) purely so the annotation processor has a module to process; scenario code deliberately uses the plain public `Glide.with(context)` / `Glide.get(context)` API rather than the generated `GlideApp` class, to avoid any uncertainty over the codegen's target package.
- Same public API as `android/glide-4.14.0` and `android/glide-4.15.0`; scenario code is unchanged apart from the version bump.
