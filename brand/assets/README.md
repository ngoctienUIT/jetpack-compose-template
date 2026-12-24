# Brand assets

Drop replacement assets here, then run:

```bash
make brand-apply
# or individual steps:
./scripts/brand apply icons
./scripts/brand apply splash
./scripts/brand apply firebase
```

`make brand-apply` is **idempotent** — it removes old generated resources before copying new ones, so you can run it again safely after changing assets.

## icons/

If both formats exist for one name, the XML file is used.

| File | Description |
|------|-------------|
| `ic_launcher_foreground.xml` or `.png` | The logo. A vector, or a 432×432 PNG with a transparent background |
| `ic_launcher_background.xml` or `.png` | Optional. Without it, the background is `splash_background_color` |
| `ic_stat_notification.xml` or `.png` | Optional notification icon, a white shape on a transparent background |

Keep the logo inside the middle two thirds: launchers crop the edges.

## splash/

Optional. Without it, the splash screen shows the launcher icon.

| File | Description |
|------|-------------|
| `splash_logo.png` or `splash_logo.xml` | Splash logo (432×432 PNG recommended) |

## firebase/

| Path | Description |
|------|-------------|
| `staging/google-services.json` | Firebase config for staging flavor |
| `production/google-services.json` | Firebase config for production flavor |

`package_name` must match `application_id` (+ staging suffix) from `config/brand.properties`.

See also `app/src/*/google-services.json.example` for placeholder structure.
