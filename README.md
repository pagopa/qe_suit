# qe_suit

## Maven structure

The repository is organized with a root aggregator POM (`pom.xml`) that collects the main modules of the suite:

- `frontend-e2e-framework` (separate project with its own aggregator POM)
- `common`
- `interop`
- `send`
- `pst-maven-plugin` (Maven plugin for PST generator orchestration via `pst:generate`)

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

### Interop session authentication

The BFF session signing key uses the environment declared in `spring.config.activate.on-profile` (`dev` or `qa`). On a session-token cache miss, the suite resolves `alias/interop-bff-rsa2048-<env>` and signs and verifies the JWT with AWS KMS. The suite's AWS identity needs `kms:DescribeKey`, `kms:Sign`, and `kms:Verify` on that key. The BFF and WEB session flows use the same provider; M2M uses it for BFF bootstrap only, not for signing OAuth vouchers.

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
