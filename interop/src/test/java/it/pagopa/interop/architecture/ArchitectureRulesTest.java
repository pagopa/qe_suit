package it.pagopa.interop.architecture;

import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.LambdaExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import it.pagopa.infrastructure.reporting.contract.config.ContractChannelConfig;
import it.pagopa.infrastructure.reporting.contract.config.ContractReportConfig;
import it.pagopa.infrastructure.reporting.contract.config.ContractReportConfigurationLoader;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.junit.jupiter.api.Assertions.fail;

@AnalyzeClasses(
        packages = "it.pagopa.interop",
        importOptions = ImportOption.DoNotIncludeTests.class
)
public class ArchitectureRulesTest {

    private static final List<String> ROOT_PACKAGES = List.of("common", "bff", "web");
    private static final List<String> ALLOWED_VERTICAL_PACKAGES = List.of("application", "domain", "infrastructure");
    private static final List<String> ALLOWED_GLOBAL_PACKAGES = List.of("infrastructure", "kernel");

    private static final Set<String> COMMON_ALLOWED_PATTERNS = Set.of("Gateway", "UseCase", "Config", "Steps", "Validator", "Command", "Factory", "Exception", "Journey", "JourneyModule", "JourneyImpl", "InvocationHandler", "LifecyclePlanner", "LifecycleStep", "Traversal");
    private static final Set<String> COMMON_EXCLUDED_SEGMENTS = Set.of("domain", "kernel", "infrastructure");

    @ArchTest
    static final ArchRule application_must_not_depend_on_infrastructure =
            noClasses()
                    .that().resideInAnyPackage("..application..")
                    .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..");

    @ArchTest
    static final ArchRule domain_must_not_depend_on_infrastructure =
            noClasses()
                    .that().resideInAnyPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage("..infrastructure..");
    @ArchTest
    static final ArchRule common_application_must_not_depend_on_infrastructure_or_generated =
            noClasses()
                    .that().resideInAnyPackage("..common..application..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..infrastructure..", "..generated..");

    @ArchTest
    static final ArchRule common_domain_must_not_depend_on_infrastructure_or_generated =
            noClasses()
                    .that().resideInAnyPackage("..common..domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("..infrastructure..", "..generated..");

    @Test
    void packages_under_common_bff_web_must_follow_global_or_vertical_structure() {
        var imported = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("it.pagopa.interop");

        Set<String> invalidPackages = new TreeSet<>();

        for (JavaClass javaClass : imported) {
            String packageName = javaClass.getPackageName();

            for (String root : ROOT_PACKAGES) {
                String prefix = "it.pagopa.interop." + root + ".";
                if (!packageName.startsWith(prefix)) {
                    continue;
                }

                String remainder = packageName.substring(prefix.length());
                String[] segments = remainder.split("\\.");

                if (segments.length == 0 || segments[0].isBlank()) {
                    continue;
                }

                // Caso 1: package globale consentito (es. common.infrastructure)
                if (ALLOWED_GLOBAL_PACKAGES.contains(segments[0])) {
                    continue;
                }

                // Caso 2: verticale classica -> <verticalSlice>.<layer>
                if (segments.length < 2) {
                    invalidPackages.add(packageName);
                    continue;
                }

                String layer = segments[1];
                if (!ALLOWED_VERTICAL_PACKAGES.contains(layer)) {
                    invalidPackages.add(packageName);
                }
            }
        }

        if (!invalidPackages.isEmpty()) {
            fail("Trovati package non consentiti sotto common/bff/web: " + invalidPackages);
        }
    }

    @Test
    void channel_implementations_of_common_classes_must_have_channel_prefix() {
        var imported = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("it.pagopa.interop");

        Set<String> violations = new TreeSet<>();

        for (JavaClass javaClass : imported) {
            checkNamingConvention(javaClass, violations);
        }

        if (!violations.isEmpty()) {
            fail("Violazioni naming classi architetturali nei channel: " + violations);
        }
    }

    @Test
    void gateway_classes_must_not_depend_on_cucumber_directly_or_indirectly() {
        var imported = new ClassFileImporter()
                .withImportOption(new ImportOption.DoNotIncludeTests())
                .importPackages("it.pagopa.interop");

        Set<String> violations = new TreeSet<>();

        for (JavaClass javaClass : imported) {
            if (!javaClass.getSimpleName().endsWith("Gateway")) {
                continue;
            }

            Optional<List<JavaClass>> path = findPathToCucumber(javaClass, new HashSet<>());
            path.ifPresent(javaClasses -> violations.add(formatPath(javaClasses)));
        }

        if (!violations.isEmpty()) {
            fail("Gateway con dipendenze dirette/indirette da Cucumber: " + violations);
        }
    }

//    @Test
//    void java_source_files_must_have_less_than_200_lines() throws Exception {
//        Path sourceRoot = Path.of("src/main/java");
//        Set<String> violations = new TreeSet<>();
//
//        try (Stream<Path> paths = Files.walk(sourceRoot)) {
//            paths.filter(path -> path.toString().endsWith(".java"))
//                    .forEach(path -> {
//                        try (Stream<String> linesStream = Files.lines(path)) {
//                            long lines = linesStream.count();
//                            if (lines >= 200) {
//                                violations.add(path + " (" + lines + " lines)");
//                            }
//                        } catch (IOException e) {
//                            throw new UncheckedIOException(e);
//                        }
//                    });
//        }
//
//        if (!violations.isEmpty()) {
//            fail("Classi con 200 o più righe: " + violations);
//        }
//    }

    @Test
    void java_test_files_must_end_with_test_suffix() throws Exception {
        Path testRoot = Path.of("src/test/java");
        Path contractMockRoot = testRoot.resolve("it/pagopa/interop/suite/contract/mock");
        Set<String> violations = new TreeSet<>();

        try (Stream<Path> paths = Files.walk(testRoot)) {
            paths.filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        String fileName = path.getFileName().toString();
                        if ("package-info.java".equals(fileName) || "module-info.java".equals(fileName)) {
                            return;
                        }
                        if (!fileName.endsWith("Test.java") && !isContractMockPayload(path, contractMockRoot)) {
                            violations.add(path.toString());
                        }
                    });
        }

        if (!violations.isEmpty()) {
            fail("I file sotto src/test/java devono terminare con 'Test', salvo i DTO mock e le costanti "
                    + "nel package suite.contract.mock: " + violations);
        }
    }

    private static boolean isContractMockPayload(Path path, Path contractMockRoot) {
        if (!path.getParent().startsWith(contractMockRoot)) {
            return false;
        }
        String fileName = path.getFileName().toString();
        if (Set.of("MockIds.java", "MockDefaults.java").contains(fileName)) {
            return contractMockRoot.equals(path.getParent());
        }
        if (!fileName.endsWith("Mock.java")) {
            return false;
        }
        String className = fileName.substring(0, fileName.length() - ".java".length());
        String dtoName = className.substring(0, className.length() - "Mock".length());
        String relativePackage = contractMockRoot.relativize(path.getParent()).toString()
                .replace(java.io.File.separatorChar, '.');
        String packageName = "it.pagopa.interop.suite.contract.mock"
                + (relativePackage.isEmpty() ? "" : "." + relativePackage);
        try {
            Class<?> mock = Class.forName(packageName + "." + className,
                    false, ArchitectureRulesTest.class.getClassLoader());
            if (it.pagopa.infrastructure.suit.mocking.ApiMockScenario.class.isAssignableFrom(mock)) {
                return java.lang.reflect.Modifier.isPublic(mock.getModifiers())
                        && (java.lang.reflect.Modifier.isAbstract(mock.getModifiers())
                            || Arrays.stream(mock.getConstructors()).anyMatch(c -> c.getParameterCount() == 0));
            }
            Class<?> dto = mock.getSuperclass();
            return dto != null
                    && dto.getName().equals("it.pagopa.interop.generated.openapi.clients.bff.model." + dtoName)
                    && Arrays.stream(mock.getDeclaredFields())
                            .allMatch(field -> java.lang.reflect.Modifier.isStatic(field.getModifiers()));
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static boolean isWebBehaviourTest(JavaClass type) {
        return type.getPackageName().startsWith("it.pagopa.interop.suite.contract.")
                && isWebBehaviourTestName(type.getSimpleName());
    }

    private static boolean isWebBehaviourTestName(String name) {
        return name.startsWith("Web") && Stream.of("NavigationTest", "PaginationTest", "PollingTest",
                "FilteringTest", "SortingTest", "AuthorizationTest", "ExportTest")
                .anyMatch(name::endsWith);
    }

    @Test
    void web_behaviour_tests_must_use_the_page_model_and_describe_the_requirement() throws IOException {
        StaticJavaParser.getParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
        Path contractRoot = Path.of("src/test/java/it/pagopa/interop/suite/contract");
        Set<String> violations = new TreeSet<>();
        List<Path> sources;
        try (Stream<Path> paths = Files.walk(contractRoot)) {
            sources = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().startsWith("Web"))
                    .filter(path -> path.toString().endsWith("Test.java")).toList();
        }
        for (Path source : sources) {
            var unit = StaticJavaParser.parse(source);
            for (var type : unit.getTypes()) {
                String name = type.getNameAsString();
                boolean behaviour = isWebBehaviourTestName(name);
                boolean contract = name.startsWith("Web") && name.endsWith("ContractTest");
                if (!behaviour && !contract) continue;
                for (var imported : unit.getImports()) {
                    String qualified = imported.getNameAsString();
                    boolean newWebTest = behaviour || source.getParent().getFileName().toString().equals("producer_dashboard");
                    if ((newWebTest && qualified.startsWith("org.openqa.selenium"))
                            || qualified.equals("it.frontend.e2e.framework.web.WebPresentationGateway")
                            || (imported.isAsterisk() && qualified.equals("it.frontend.e2e.framework.web"))
                            || qualified.startsWith("it.frontend.e2e.framework.annotation.selector")
                            || qualified.startsWith("it.frontend.e2e.framework.core.model.selector")) {
                        violations.add(source + " | direct browser/selector import: " + qualified);
                    }
                }
                // Apply the new description convention to new behavioural tests and the dashboard vertical.
                if (behaviour || source.getParent().getFileName().toString().equals("producer_dashboard")) {
                    if (!hasNonBlankAnnotation(type, "Description") || !hasNonBlankAnnotation(type, "DisplayName")) {
                        violations.add(source + " | missing or empty class @Description/@DisplayName");
                    }
                    if (type instanceof ClassOrInterfaceDeclaration declaration) {
                        for (var method : declaration.getMethods()) {
                            if (hasAnnotation(method, "TestFactory") || hasAnnotation(method, "Test")) {
                                if (!hasNonBlankAnnotation(method, "Description")
                                        || !hasNonBlankAnnotation(method, "DisplayName")) {
                                    violations.add(source + "#" + method.getNameAsString()
                                            + " | missing or empty test @Description/@DisplayName");
                                }
                            }
                        }
                    }
                }
            }
        }
        if (!violations.isEmpty()) fail("Violazioni dei test web:\n" + String.join("\n", violations));
    }

    private static boolean hasAnnotation(com.github.javaparser.ast.nodeTypes.NodeWithAnnotations<?> node, String name) {
        return node.getAnnotations().stream().anyMatch(annotation -> annotation.getName().getIdentifier().equals(name));
    }

    private static boolean hasNonBlankAnnotation(
            com.github.javaparser.ast.nodeTypes.NodeWithAnnotations<?> node, String name) {
        return node.getAnnotations().stream()
                .filter(annotation -> annotation.getName().getIdentifier().equals(name))
                .filter(annotation -> annotation.isSingleMemberAnnotationExpr())
                .map(annotation -> annotation.asSingleMemberAnnotationExpr().getMemberValue())
                .anyMatch(value -> value.isStringLiteralExpr()
                        ? !value.asStringLiteralExpr().asString().isBlank()
                        : value.isTextBlockLiteralExpr() && !value.asTextBlockLiteralExpr().getValue().isBlank());
    }

    @Test
    void contract_test_classes_must_not_declare_junit_execution_annotation() {
        var imported = new ClassFileImporter()
                .importPackages("it.pagopa.interop");

        Set<String> violations = new TreeSet<>();

        for (JavaClass javaClass : imported) {
            if (!javaClass.getSimpleName().endsWith("ContractTest") && !isWebBehaviourTest(javaClass)) {
                continue;
            }

            boolean hasExecutionAnnotation = javaClass.getAnnotations().stream()
                    .anyMatch(annotation -> annotation.getRawType().getFullName().equals("org.junit.jupiter.api.parallel.Execution"));

            if (hasExecutionAnnotation) {
                violations.add(javaClass.getFullName());
            }
        }

        if (!violations.isEmpty()) {
            fail("I ContractTest e i test di comportamento web non devono dichiarare @Execution. "
                    + "La configurazione deve passare esclusivamente per junit-platform.properties: " + violations);
        }
    }

    @Test
    void contract_test_classes_must_start_with_configured_channel_prefix() {

        ContractReportConfig contractReportConfig =
                new ContractReportConfigurationLoader().load();

        List<String> allowedPrefixes =
                contractReportConfig.channels()
                        .values()
                        .stream()
                        .map(ContractChannelConfig::classPrefix)
                        .filter(prefix -> prefix != null && !prefix.isBlank())
                        .toList();

        var imported = new ClassFileImporter()
                .importPackages("it.pagopa.interop");

        Set<String> violations = new TreeSet<>();

        for (JavaClass javaClass : imported) {

            if (!javaClass.getSimpleName().endsWith("ContractTest") && !isWebBehaviourTest(javaClass)) {
                continue;
            }

            String className =
                    javaClass.getSimpleName();

            boolean hasValidPrefix =
                    allowedPrefixes.stream()
                            .anyMatch(prefix ->
                                    startsWithIgnoreCase(
                                            className,
                                            prefix
                                    )
                            );

            if (!hasValidPrefix) {
                violations.add(
                        javaClass.getFullName()
                                + " (expected prefix one of: "
                                + allowedPrefixes
                                + ")"
                );
            }
        }

        if (!violations.isEmpty()) {
            fail(
                    "I ContractTest e i test di comportamento web devono iniziare con "
                            + "uno dei class-prefix configurati in contract-report.channels: "
                            + violations
            );
        }
    }

    @Test
    void api_contract_factory_names_must_match_api_operation_names()
            throws IOException {

        StaticJavaParser.getParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);

        Path testRoot = Path.of("src/test/java");
        Set<String> violations = new TreeSet<>();

        List<Path> sourceFiles;
        try (Stream<Path> paths = Files.walk(testRoot)) {
            sourceFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith("ContractTest.java"))
                    .sorted()
                    .toList();
        }

        for (Path sourceFile : sourceFiles) {
            var unit = StaticJavaParser.parse(sourceFile);

            for (ClassOrInterfaceDeclaration contractClass
                    : unit.findAll(ClassOrInterfaceDeclaration.class)) {

                String className = contractClass.getNameAsString();

                boolean isApiContract = className.endsWith("ContractTest")
                        && (startsWithIgnoreCase(className, "Bff")
                        || startsWithIgnoreCase(className, "M2M"));

                if (!isApiContract) {
                    continue;
                }

                for (var factory : contractClass.getMethods()) {
                    boolean isTestFactory = factory.getAnnotations().stream()
                            .anyMatch(annotation ->
                                    annotation.getNameAsString().equals("TestFactory")
                                            || annotation.getNameAsString().equals(
                                            "org.junit.jupiter.api.TestFactory"
                                    )
                            );

                    if (!isTestFactory) {
                        continue;
                    }

                    for (MethodCallExpr apiCall
                            : factory.findAll(MethodCallExpr.class)) {

                        if (!apiCall.getNameAsString().equals("apiCall")
                                || apiCall.getArguments().size() != 1
                                || !(apiCall.getArgument(0) instanceof LambdaExpr lambda)) {
                            continue;
                        }

                        List<Expression> operations = new ArrayList<>();

                        if (lambda.getBody() instanceof ExpressionStmt statement) {
                            operations.add(statement.getExpression());
                        } else if (lambda.getBody().isBlockStmt()) {
                            for (var statement
                                    : lambda.getBody().asBlockStmt().getStatements()) {
                                if (statement instanceof ReturnStmt returnStatement) {
                                    returnStatement.getExpression()
                                            .ifPresent(operations::add);
                                }
                            }
                        }

                        for (Expression expression : operations) {
                            while (expression.isEnclosedExpr()) {
                                expression = expression.asEnclosedExpr().getInner();
                            }

                            if (!(expression instanceof MethodCallExpr operation)) {
                                continue;
                            }

                            String expectedName = operation.getNameAsString();
                            String actualName = factory.getNameAsString();

                            if (!actualName.equals(expectedName)) {
                                violations.add(
                                        sourceFile + " | " + className + "#" + actualName
                                                + " | nome atteso: " + expectedName
                                );
                            }
                        }
                    }
                }
            }
        }

        if (!violations.isEmpty()) {
            fail(
                    "Il nome dei metodi @TestFactory deve coincidere con "
                            + "l'operazione invocata in .apiCall(...):\n"
                            + String.join("\n", violations)
            );
        }
    }

    private static boolean startsWithIgnoreCase(
            String value,
            String prefix) {

        if (value == null || prefix == null) {
            return false;
        }

        if (prefix.length() > value.length()) {
            return false;
        }

        return value.regionMatches(
                true,
                0,
                prefix,
                0,
                prefix.length()
        );
    }

    private static void checkNamingConvention(JavaClass javaClass, Set<String> violations) {
        String packageName = javaClass.getPackageName();
        String fullName = javaClass.getFullName();
        String simpleName = javaClass.getSimpleName();

        if (!packageName.startsWith("it.pagopa.interop.")) return;
        if (packageName.startsWith("it.pagopa.interop.generated.")) return;
        if (fullName.contains("$")) return;

        String[] segments = packageName.substring("it.pagopa.interop.".length()).split("\\.");
        if (segments.length == 0) return;

        String channel = segments[0];

        if ("common".equals(channel)) {
            checkCommonNaming(fullName, simpleName, segments, violations);
        } else {
            checkChannelNaming(fullName, simpleName, channel, violations);
        }
    }

    private static void checkCommonNaming(String fullName, String simpleName, String[] segments, Set<String> violations) {
        boolean isExcluded = COMMON_EXCLUDED_SEGMENTS.stream().anyMatch(s -> isInSegments(segments, s));
        if (isExcluded) return;

        boolean hasValidSuffix = COMMON_ALLOWED_PATTERNS.stream().anyMatch(simpleName::endsWith);
        if (!hasValidSuffix) {
            violations.add(fullName + " (expected suffix one of: " + COMMON_ALLOWED_PATTERNS + ")");
        }
    }

    private static void checkChannelNaming(String fullName, String simpleName, String channel, Set<String> violations) {
        boolean isCorePattern = COMMON_ALLOWED_PATTERNS.stream().anyMatch(simpleName::endsWith);
        if (!isCorePattern) return;

        String expectedPrefix = expectedPrefixForChannel(channel);
        if (!simpleName.startsWith(expectedPrefix)) {
            violations.add(fullName + " (expected prefix: " + expectedPrefix + ")");
        }
    }

    private static boolean isInSegments(String[] segments, String target) {
        for (String s : segments) {
            if (target.equals(s)) return true;
        }
        return false;
    }

    private static String capitalize(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private static String expectedPrefixForChannel(String channel) {
        if (channel == null || channel.isBlank()) {
            return channel;
        }
        if (channel.chars().anyMatch(Character::isDigit)) {
            return channel.toUpperCase();
        }
        return capitalize(channel);
    }

    private static Optional<List<JavaClass>> findPathToCucumber(JavaClass sourceClass, Set<String> visited) {
        if (isCucumberClass(sourceClass)) {
            return Optional.of(List.of(sourceClass));
        }

        if (!visited.add(sourceClass.getFullName())) {
            return Optional.empty();
        }

        for (var dependency : sourceClass.getDirectDependenciesFromSelf()) {
            JavaClass targetClass = dependency.getTargetClass();

            if (isCucumberClass(targetClass)) {
                return Optional.of(List.of(sourceClass, targetClass));
            }

            if (!targetClass.getPackageName().startsWith("it.pagopa.interop.")) {
                continue;
            }

            Optional<List<JavaClass>> tailPath = findPathToCucumber(targetClass, visited);
            if (tailPath.isPresent()) {
                List<JavaClass> fullPath = new ArrayList<>();
                fullPath.add(sourceClass);
                fullPath.addAll(tailPath.get());
                return Optional.of(fullPath);
            }
        }

        return Optional.empty();
    }

    private static boolean isCucumberClass(JavaClass javaClass) {
        String packageName = javaClass.getPackageName();
        return packageName.startsWith("io.cucumber.")
                || packageName.contains(".cucumber.");
    }

    private static String formatPath(List<JavaClass> classes) {
        return classes.stream()
                .map(JavaClass::getFullName)
                .reduce((left, right) -> left + " -> " + right)
                .orElse("<empty-path>");
    }
}
