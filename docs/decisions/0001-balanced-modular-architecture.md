# ADR 0001: Balanced modular architecture

Status: Accepted

`app` starts the app and wires everything together. Shared code lives in focused `core` modules. Each
feature is a module of its own. Dependencies go one way: `app → feature → core`.

Features never depend on each other. `template.android.feature` fails the build when one does. A feature
opens another feature's screen through a route in `core:navigation`, and registers its own screens with a
Hilt `@IntoSet` binding, so adding a feature does not touch shared navigation code.

This lets people work on separate features with few merge conflicts and rebuilds less code after a change.
The cost is one Gradle file and one Hilt module per feature, which `make gen-feature` writes. Domain and
data layers stay as packages inside a feature; separate modules for them would add build files without
giving anyone more independence.
