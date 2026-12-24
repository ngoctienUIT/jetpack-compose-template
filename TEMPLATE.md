# Start a new app from this template

## 1. Create the project

```bash
make create-project
```

It asks for the names, package and API URLs. To pass everything at once:

```bash
python3 scripts/create_project.py \
  --project-name acme-shop \
  --package com.acme.shop \
  --app-name "Acme Shop" \
  --staging-app-name "Acme Shop Staging" \
  --staging-api-url https://staging-api.acme.com/ \
  --production-api-url https://api.acme.com/ \
  --primary-color "#C62828" \
  --primary-dark-color "#8E0000" \
  --icon ~/Downloads/acme-logo.png \
  --output ../acme-shop
```

The new project is renamed, branded, compiled and tested before the command reports success. It never
contains this template's Firebase projects, your local secrets or this template's licence.
`python3 scripts/create_project.py --help` lists every option.

## 2. Make it yours

- [ ] Commit it and push it to the new repository. Everyone who clones it can build straight away.
- [ ] Create a staging and a production Firebase project. Put the files in
      `brand/assets/firebase/staging/` and `brand/assets/firebase/production/`, then run
      `make brand-apply`. Production releases are blocked until you do.
- [ ] If the app uses Google or Facebook login, put the ids in `secrets/env.*.properties.example` and commit
      them. They ship inside the app, so they are not secrets. An empty id turns that login off.
- [ ] Replace `@mobile-platform` and `@security` in `.github/CODEOWNERS` with your own teams.
- [ ] Add a `LICENSE` if the project needs one.

## 3. Match your backend

- [ ] Compare `AuthApiService` in `core:auth` with your API: login, sign-up, refresh, social login and
      `POST auth/forgot-password`.
- [ ] Check which device details `AppInfoConfig` sends as headers.
- [ ] Update `NotificationRouteHandler` with your notification types.
- [ ] Delete the sample screens you do not need. For a feature module, remove its folder, its line in
      `settings.gradle.kts`, its line in `app/build.gradle.kts` and its routes. If it is one of the bottom
      tabs, also remove it from `BottomNavTab` and `MainScreen`.
- [ ] Replace the sample `User` table before the first release ([guide](README_ROOM.md)).

## 4. Before the first release

- [ ] Create a keystore, copy `secrets/signing.properties.example` to `secrets/signing.properties` and
      fill it in.
- [ ] Run `make verify` and `make bundle-production`, then install the release build and use it.
- [ ] Protect the main branch and require the CI check.

# Change the template itself

Run `make verify` and `make smoke` before you open a pull request. `make smoke` creates a project, clones
it, adds a feature and builds the result. CI runs both.

Anything between `template-only:start` and `template-only:end` in the Markdown files, `Makefile` and CI
files is removed from new projects.
