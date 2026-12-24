.PHONY: gen-feature brand-validate brand-dry-run brand-apply verify quality test assemble-staging bundle-production
# template-only:start
.PHONY: create-project smoke

create-project:
	python3 scripts/create_project.py

# Creates a project from this template, clones it, adds a feature, then builds and tests the clone.
smoke:
	sh scripts/ci/smoke_test.sh
# template-only:end

# make gen-feature NAME=OrderHistory
gen-feature:
	@name="$(NAME)"; [ -n "$$name" ] || read -p "Feature name (e.g. OrderHistory): " name; \
	python3 scripts/gen_feature_module.py "$$name"

brand-validate:
	./scripts/brand validate

brand-dry-run:
	./scripts/brand apply --dry-run

brand-apply:
	./scripts/brand apply

# :app lints every module, so the library modules need no lint run of their own.
QUALITY_TASKS := ktlintCheck detekt :app:lintStagingDebug
TEST_TASKS := testDebugUnitTest testStagingDebugUnitTest koverXmlReportDebug koverXmlReportStagingDebug

# Everything CI checks, in one Gradle run so the tasks share work and run in parallel.
verify: brand-validate
	python3 -m unittest discover -s scripts/tests
	./gradlew $(QUALITY_TASKS) $(TEST_TASKS) :app:assembleStagingDebug

quality:
	./gradlew $(QUALITY_TASKS)

test:
	python3 -m unittest discover -s scripts/tests
	./gradlew $(TEST_TASKS)

assemble-staging:
	./gradlew :app:assembleStagingDebug

bundle-production:
	./gradlew :app:bundleProductionRelease
