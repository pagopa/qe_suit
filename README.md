# qe_suit

## Maven structure

Use JDK 27 to compile and run the test suites. `mvn -version` should report Java 27.
Run a clean build after switching JDKs so Maven does not reuse Java 17 class files.

The repository is organized with a root aggregator POM (`pom.xml`) that collects the main modules of the suite:

- `frontend-e2e-framework` (separate project with its own aggregator POM)
- `common`
- `interop`
- `send`
- `ndc`

`pst-maven-plugin` is built separately. The plugin itself still targets Java 17, but running it
against the suite (including its PST integration fixture) requires JDK 27.

The `common`, `interop`, and `send` modules can also be compiled selectively, allowing Maven to automatically resolve the dependencies required by the reactor.

## Documentation

The repository's technical documentation is available in the [`docs/`](docs/) directory:

- [`docs/architecture/repository-map.md`](docs/architecture/repository-map.md): module and dependency map
- [`docs/architecture/component-responsibilities.md`](docs/architecture/component-responsibilities.md): component responsibilities and architectural rules
- [`docs/flows/test-implementation-flow.md`](docs/flows/test-implementation-flow.md): workflow for implementing and verifying tests

### Compile a specific module

The recommended approach is to start from the root POM and use `-pl` together with `-am`:

```powershell
mvn -f "C:\path\to\qe_suit\pom.xml" -pl :interop-suite -am clean install -DskipTests
```

In this example:

- `-f` tells Maven which `pom.xml` to use
- `-pl :interop-suite` selects the `interop` module
- `-am` also builds the modules that `interop` depends on

If you are already in the directory containing the root POM, you can omit `-f`:

```powershell
mvn -pl :interop-suite -am clean install -DskipTests
```

To work from a single module directory instead, without going through the root reactor, you can run Maven directly in that directory. In this case, however, the dependencies must already be resolved in the local or remote repository.

## Git hooks setup

The `./.github/scripts/setup-hooks.sh` script configures the repository's local Git hooks.

In particular, it:

- sets `core.hooksPath` to `.githooks` (a local setting in `.git/config`)
- makes the `.githooks/commit-msg` and `.githooks/pre-push` files executable

This configuration does not change Git's global settings; it applies only to this working copy.

### Execution on Windows

Run the script from Git Bash (recommended), starting from the repository root:

```bash
cd /c/path/to/qe_suit
bash .github/scripts/setup-hooks.sh
```

_[TODO]_ instructions for running the script from PowerShell.

### Quick verification

Check that the hooks path was set correctly:

```powershell
git config --local --get core.hooksPath
```

The expected output is `.githooks`.

### IntelliJ usage

Because the configuration is saved in the local repository (`.git/config`), commits and pushes performed from IntelliJ normally use these hooks as well, unless the IDE or Git client explicitly disables their execution.
