"""Narrow runtime noise policies for observed Interop RAE regressions.

These transformations apply to matcher inputs only, never persisted error logs.
Keep unknown frames, diagnostics, mutation targets, types and policy assertions.
Do not treat runtime normalization as a new QA approval.
"""
from __future__ import annotations

import base64
import binascii
import json
import re
from datetime import datetime

_FRAME = re.compile(r'^\s*at\s+(?P<method>\S+)\((?P<source>[^():\n]*)(?::(?P<line>\d+))?\)\s*$')
_ELIDED = re.compile(r'^\s*\.\.\. \d+ more\s*$')
_CAUSE = re.compile(r'^\s*(?:Caused by:|Suppressed:)\s+\S+')
_CONTRACT = 'java.lang.AssertionError: HTTP contract expectation failed'
_PREFIX = 'it.pagopa.infrastructure.contract.http.'
_DIAGNOSTICS = _PREFIX + 'HttpContractFailureDiagnostics.enrich'
_EXECUTOR = _PREFIX + 'HttpContractRuntimeCaseExecutor.execute'
_BUILDER = _PREFIX + 'HttpContractInvocationBuilder.lambda$toDynamicTest$0'
_WRAPPER = _PREFIX + 'ScenarioExecutable.execute'
_GROOVY = 'org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache'
_FORK_JOIN = {
    'ForkJoinTask.doExec': 'ForkJoinTask.java',
    'ForkJoinTask.awaitDone': 'ForkJoinTask.java',
    'ForkJoinTask.join': 'ForkJoinTask.java',
    'ForkJoinTask.get': 'ForkJoinTask.java',
    'ForkJoinPool$WorkQueue.topLevelExec': 'ForkJoinPool.java',
    'ForkJoinPool.scan': 'ForkJoinPool.java',
    'ForkJoinPool.runWorker': 'ForkJoinPool.java',
    'ForkJoinPool.helpJoin': 'ForkJoinPool.java',
    'ForkJoinWorkerThread.run': 'ForkJoinWorkerThread.java',
}
_UUID4 = re.compile(r'(?i)^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$')
_TIMESTAMP = re.compile(r'^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d+)?(?:Z|[+-]\d\d:\d\d)$')
_FIXTURE = re.compile(r'^(?P<prefix>eservice-template|eservice|version-description|target-description|target|purpose-template|purpose-description|purpose|free-of-charge-reason|reason|annotation|description|name|producer-keychain|producer-key|client|answer-value|key)-(?P<tail>[A-Za-z0-9]{6,80})$')
_FIXTURE_PREFIXES = {
    'name': {'eservice', 'eservice-template', 'name', 'client', 'key', 'producer-key', 'producer-keychain'},
    'description': {'description', 'version-description'},
    'title': {'purpose'}, 'intendedTarget': {'target'},
    'targetDescription': {'target-description'}, 'purposeTitle': {'purpose-template'},
    'purposeDescription': {'purpose-description'}, 'freeOfChargeReason': {'reason'},
    'purposeFreeOfChargeReason': {'free-of-charge-reason'},
}
_ID_FIELDS = {'id', 'correlationId', 'eserviceId', 'eServiceId', 'descriptorId',
              'consumerId', 'producerId', 'riskAnalysisId', 'purposeId', 'versionId',
              'purposeTemplateId', 'clientId', 'producerKeychainId', 'delegationId',
              'attributeId', 'agreementId', 'tenantId'}
_NUM_FIELDS = {'responseTime', 'resourceAvailableTime', 'maxResultSet'}
_JSON_LABELS = ('payload', 'pathParams', 'queryParams', 'responseBody')
_RESERVED = '__RAE_RUNTIME_'
_URL_MUTATION = re.compile(r'^A URL injected http://injected\.example\.test with id URL-[A-Za-z0-9]{5}$')


def _contract_context(test_id, lines):
    """Require both a real HTTP-contract diagnostic and matching test metadata."""
    if not lines or lines[0].strip() != _CONTRACT:
        return None
    if not re.match(r'^(?:Bff|M2Mv3|M2M)\w+ContractTest::\w+::\[(?:payload|path|path_params|query|query_params)\] ', test_id, re.I):
        return None
    metadata = {}
    for line in lines[1:]:
        if _FRAME.match(line):
            break
        m = re.match(r'^- (scope|scenario|targetPath|mutationKind|mutationValue|expectationOrigin|responseStatus):\s*(.*)$', line.strip())
        if m:
            if m[1] in metadata:
                return None
            metadata[m[1]] = m[2]
    required = {'scope', 'scenario', 'targetPath', 'mutationKind', 'mutationValue', 'expectationOrigin', 'responseStatus'}
    if set(metadata) != required:
        return None
    test_id = test_id.removesuffix(' [report.json]')
    if not test_id.endswith(' @ ' + metadata['targetPath']) or (' ' + metadata['scenario'] + ' @ ') not in test_id:
        return None
    return metadata


def _normalized_stack(lines, contract):
    """Remove only proven execution wrappers in their original stack region."""
    out = []
    outer = False
    cause = False
    assertion_cause = False
    seen_frame = False
    previous_was_frame = False
    contract_frames = [m for line in lines if (m := _FRAME.match(line))]
    trusted_outer = (contract and len(contract_frames) >= 3 and
                     [m['method'] for m in contract_frames[:3]] == [_DIAGNOSTICS, _EXECUTOR, _BUILDER] and
                     [m['source'] for m in contract_frames[:3]] == ['HttpContractFailureDiagnostics.java', 'HttpContractRuntimeCaseExecutor.java', 'HttpContractInvocationBuilder.java'])
    for line in lines:
        m = _FRAME.match(line)
        if m:
            method, source, number = m['method'], m['source'], m['line']
            if trusted_outer and not cause and method == _BUILDER and source == 'HttpContractInvocationBuilder.java':
                outer = True
                # QA-19952 changed the same lambda from line 94 to 96.
                if number in {'94', '96'}:
                    line = line[:m.start('line')] + '94' + line[m.end('line'):]
            elif trusted_outer and outer and not cause:
                simple = method.removeprefix('java.base/java.util.concurrent.')
                known_scheduler = (simple != method and _FORK_JOIN.get(simple) == source)
                known_wrapper = ((method == _WRAPPER and source == 'ScenarioExecutable.java' and number == '23') or
                                 (method == 'java.base/java.util.Optional.ifPresent' and source == 'Optional.java' and number == '178'))
                if known_scheduler or known_wrapper:
                    seen_frame = previous_was_frame = True
                    continue
                # Unknown frame ends the removable wrapper region.
                outer = False
            if trusted_outer and assertion_cause and method == _GROOVY and source == 'IndyInterface.java' and number == '344':
                seen_frame = previous_was_frame = True
                continue
            seen_frame = previous_was_frame = True
        else:
            if _CAUSE.match(line) and seen_frame:
                cause = True
                assertion_cause = line.strip() == 'Caused by: java.lang.AssertionError: 1 expectation failed.'
                outer = False
            elif line.strip() and _ELIDED.fullmatch(line) and cause and previous_was_frame:
                # Preserve marker presence and cause boundaries, not frame count.
                line = '... __RAE_RUNTIME_ELIDED_FRAMES__ more'
            elif line.strip():
                outer = False
            if line.strip():
                previous_was_frame = False
        out.append(line)
    return out


def _unique_pairs(pairs):
    obj = {}
    for k, v in pairs:
        if k in obj:
            raise ValueError('duplicate JSON key')
        obj[k] = v
    return obj


def _pointer(path):
    return '/' + '/'.join(str(p).replace('~', '~0').replace('/', '~1') for p in path)


def _protected(label, path, meta):
    scope = {'PAYLOAD': 'payload', 'PATH': 'pathParams', 'PATH_PARAMS': 'pathParams',
             'QUERY': 'queryParams', 'QUERY_PARAMS': 'queryParams'}.get(meta['scope'])
    target = meta['targetPath']
    p = _pointer(path)
    if label == scope and (target in {'<root>', '/', ''} or p == target or p.startswith(target + '/') or target.startswith(p + '/')):
        return True
    # Do not mask an echoed mutation on the response side either.
    return label == 'responseBody' and (p == target or p.startswith(target + '/'))


def _fixture_path(path, prefix):
    if path[-1] == 'text':
        return len(path) >= 2 and path[-2] == 'annotation' and prefix == 'annotation'
    if isinstance(path[-1], int):
        return len(path) >= 2 and path[-2] in {'suggestedValues', 'values'} and prefix == 'answer-value'
    return prefix in _FIXTURE_PREFIXES.get(path[-1], set())


def _valid_timestamp(value):
    if not _TIMESTAMP.fullmatch(value):
        return False
    try:
        datetime.fromisoformat(value.replace('Z', '+00:00'))
        return True
    except ValueError:
        return False


def _rsa_fixture(value):
    """Verify a real 2048-bit RSA SPKI public key with the expected exponent.

    Lazy import: dependency is only needed for key fixture normalization.
    If unavailable or invalid, retain the original value and require review.
    """
    try:
        from cryptography.hazmat.primitives import serialization
        from cryptography.hazmat.primitives.asymmetric import rsa
        pem = base64.b64decode(value, validate=True)
        if not (pem.startswith(b'-----BEGIN PUBLIC KEY-----\n') and pem.rstrip().endswith(b'-----END PUBLIC KEY-----')
                and pem.count(b'-----BEGIN PUBLIC KEY-----') == 1 and pem.count(b'-----END PUBLIC KEY-----') == 1):
            return False
        key = serialization.load_pem_public_key(pem)
        return isinstance(key, rsa.RSAPublicKey) and key.key_size == 2048 and key.public_numbers().e == 65537
    except (ImportError, ValueError, TypeError, binascii.Error):
        return False


def _contract_json(test_id, lines, meta):
    """Canonicalize typed fixture slots and retain cross-field identity relations.

    Explicit Interop runtime policy, scoped by exact diagnostic labels, JSON
    paths and known fixture formats. Unknown values and mutated fields remain
    literal. JSON objects retain all keys, array order and nonfixture values.
    """
    if meta['scope'] not in {'PAYLOAD', 'PATH', 'PATH_PARAMS', 'QUERY', 'QUERY_PARAMS'}:
        return lines
    parsed = {}
    locations = {}
    for i, line in enumerate(lines):
        if _FRAME.match(line):
            break
        m = re.match(r'^- (payload|pathParams|queryParams|responseBody):\s*(.*)$', line.strip())
        if not m:
            continue
        label, raw = m.groups()
        if label in locations:
            return lines
        locations[label] = i
        if not raw:
            continue
        try:
            parsed[label] = json.loads(raw, object_pairs_hook=_unique_pairs)
        except (ValueError, TypeError):
            # Non-JSON response bodies remain literal, never silently dropped.
            if label != 'responseBody':
                return lines
    if not parsed:
        return lines
    key_case = test_id.startswith(('BffClientContractTest::createKey::', 'BffProducerKeychainContractTest::createProducerKey::'))
    numeric_case = test_id.startswith('BffEServiceContractTest::updateDraftDescriptorTemplateInstance::')
    attribute_case = test_id.startswith(('BffCertifiedAttributeContractTest::createCertifiedAttribute::', 'BffCertifiedDiscreteAttributeContractTest::createCertifiedDiscreteAttribute::'))
    url_case = (numeric_case and meta['scenario'] == 'REPLACED_WITH_URL_INJECTION'
                and meta['scope'] == 'PAYLOAD' and meta['targetPath'] == '/audience/0'
                and _URL_MUTATION.fullmatch(meta['mutationValue']))
    # Protect any literal appearing in a mutated value, including echoes under
    # another path. This prevents a fixture alias from masking the mutation.
    protected_values = set()
    def collect_protected(label, value, path=()):
        if isinstance(value, dict):
            for k, v in value.items():
                collect_protected(label, v, path + (k,))
        elif isinstance(value, list):
            for i, v in enumerate(value):
                collect_protected(label, v, path + (i,))
        elif isinstance(value, str) and _protected(label, path, meta):
            protected_values.add(value)
    for label, obj in parsed.items():
        collect_protected(label, obj)
    # Map each distinct identity once. A changed equality/alias relationship
    # remains a changed token even when every individual value is random.
    aliases = {}
    counts = {}
    timestamps = set()
    def collect_times(label, obj, path=()):
        if isinstance(obj, dict):
            for k, v in obj.items():
                collect_times(label, v, path + (k,))
        elif isinstance(obj, list):
            for i, v in enumerate(obj):
                collect_times(label, v, path + (i,))
        elif (label == 'responseBody' and path and path[-1] in {'creationTime', 'createdAt', 'updatedAt'}
              and isinstance(obj, str) and not _protected(label, path, meta) and _valid_timestamp(obj)):
            timestamps.add(datetime.fromisoformat(obj.replace('Z', '+00:00')))
    for label, obj in parsed.items():
        collect_times(label, obj)
    time_ranks = {value: i + 1 for i, value in enumerate(sorted(timestamps))}
    def alias(kind, value):
        key = (kind, value)
        if key not in aliases:
            counts[kind] = counts.get(kind, 0) + 1
            aliases[key] = f'{_RESERVED}{kind}_{counts[kind]}__'
        return aliases[key]
    def rewrite(label, value, path=()):
        if isinstance(value, dict):
            return {k: rewrite(label, value[k], path + (k,)) for k in sorted(value)}
        if isinstance(value, list):
            return [rewrite(label, v, path + (i,)) for i, v in enumerate(value)]
        if (url_case and label == 'payload' and path == ('audience', 0)
                and isinstance(value, str) and _URL_MUTATION.fullmatch(value)):
            # Keep the exact URL-injection grammar and identity relation.
            return 'A URL injected http://injected.example.test with id ' + alias('URL_INJECTION', value)
        if not path or _protected(label, path, meta):
            return value
        leaf = path[-1]
        if isinstance(value, str):
            if value in protected_values:
                return value
            if leaf in _ID_FIELDS and _UUID4.fullmatch(value):
                # Use distinct roles for the transport correlation identifier.
                return alias('CORRELATION' if leaf == 'correlationId' else 'UUID4', value.casefold())
            if (m := _FIXTURE.fullmatch(value)) and _fixture_path(path, m['prefix']):
                # Shape, prefix and tail length remain observable.
                return m['prefix'] + '-' + alias('FIXTURE_' + str(len(m['tail'])), value)
            if label == 'responseBody' and leaf in {'creationTime', 'createdAt', 'updatedAt'} and _valid_timestamp(value):
                stamp = datetime.fromisoformat(value.replace('Z', '+00:00'))
                return f'{_RESERVED}TIMESTAMP_{time_ranks[stamp]}__'
            if label == 'payload' and path == ('key',) and key_case and _rsa_fixture(value):
                return alias('RSA2048_SPKI', value)
            if label == 'responseBody' and path == ('code',) and attribute_case and re.fullmatch(r'[0-9a-f]{64}', value):
                # Attribute identifiers are generated, but error codes under
                # errors/*/code are never covered by this rule.
                return alias('ATTRIBUTE_HASH', value)
        if (numeric_case and label == 'payload' and len(path) == 2 and path[0] == 'asyncExchangeProperties'
                and leaf in _NUM_FIELDS and type(value) is int and 1 <= value <= 10000):
            # Scope strictly to the Instancio-generated, nonmutated fixture.
            # Preserve identity across equal numeric fixture values.
            return alias('POSITIVE_INT_FIXTURE', value)
        return value
    # Canonical label order makes references consistent even if JSON object
    # key order changes. Payload comes before response to retain echo identity.
    normalized_mutation = None
    if url_case:
        normalized_mutation = 'A URL injected http://injected.example.test with id ' + alias('URL_INJECTION', meta['mutationValue'])
    rewritten = {label: rewrite(label, parsed[label]) for label in _JSON_LABELS if label in parsed}
    # Replace embedded IDs only when they refer to a value already normalized
    # in an explicitly typed slot. Unknown detail text stays exact.
    ref_aliases = {value: marker for (kind, value), marker in aliases.items() if kind == 'UUID4'}
    def embedded(obj, path=()):
        if isinstance(obj, dict):
            return {k: embedded(v, path + (k,)) for k, v in obj.items()}
        if isinstance(obj, list):
            return [embedded(v, path + (i,)) for i, v in enumerate(obj)]
        if isinstance(obj, str) and path and path[-1] == 'detail':
            for value, marker in ref_aliases.items():
                obj = re.sub(r'(?i)(?<![0-9a-f-])' + re.escape(value) + r'(?![0-9a-f-])', marker, obj)
        return obj
    if 'responseBody' in rewritten:
        rewritten['responseBody'] = embedded(rewritten['responseBody'])
    out = list(lines)
    if normalized_mutation is not None:
        for i, line in enumerate(out):
            if line.startswith('- mutationValue:'):
                out[i] = '- mutationValue: ' + normalized_mutation
                break
    for label, obj in rewritten.items():
        out[locations[label]] = '- ' + label + ': ' + json.dumps(obj, ensure_ascii=False, sort_keys=True, separators=(',', ':'))
    return out


_ORDER_HEADER = 'org.opentest4j.AssertionFailedError: [Relative e-service order across catalog pages]'
_ORDER_PATTERN = re.compile(r'^\s*' + re.escape(_ORDER_HEADER) + r'\s*Expecting actual:\s*\[([^\]]+)\]\s*to contain exactly \(and in same order\):\s*\[([^\]]+)\]\s*but there were differences at these indexes:\s*(.*?)\s*$', re.S)
_ORDER_DIFF = re.compile(r'^\s*- element at index (\d+): expected "([0-9a-f-]+)" but was "([0-9a-f-]+)"\s*$', re.I)


def _ordering_assertion(test_id, lines):
    if not test_id.startswith('[PRIVATE_CATALOG_ORDERING_PAGINATION_2]'):
        return lines
    first_frame = next((i for i, line in enumerate(lines) if _FRAME.match(line)), None)
    if first_frame is None:
        return lines
    m = _ORDER_PATTERN.fullmatch('\n'.join(lines[:first_frame]))
    if not m:
        return lines
    actual, expected = ([v.strip() for v in group.split(',')] for group in m.groups()[:2])
    if not actual or len(actual) != len(expected) or len(set(actual)) != len(actual) or set(actual) != set(expected) or actual == expected:
        return lines
    if not all(_UUID4.fullmatch(v) for v in actual):
        return lines
    observed = []
    for line in m[3].splitlines():
        diff = _ORDER_DIFF.fullmatch(line)
        if not diff:
            return lines
        observed.append((int(diff[1]), diff[2], diff[3]))
    required = [(i, e, a) for i, (e, a) in enumerate(zip(expected, actual)) if e != a]
    if observed != required:
        return lines
    return [_ORDER_HEADER + f' | same unique elements; wrong relative order; count={len(actual)}', *lines[first_frame:]]


def normalize_runtime_log(test_id: str, error: str) -> str:
    """Return a matcher-only canonical log; input and persisted evidence stay raw."""
    if _RESERVED in error:
        return '[RAE: raw internal marker collision]\n' + error  # fail closed
    lines = error.splitlines()
    meta = _contract_context(test_id, lines)
    result = _normalized_stack(lines, meta is not None)
    if meta is not None:
        result = _contract_json(test_id, result, meta)
    else:
        result = _ordering_assertion(test_id, result)
    return '\n'.join(result) + ('\n' if error.endswith('\n') else '')


def equivalent_procedure(row):
    """Explicit, narrowly scoped redaction equivalence for PIN-11313 Example #4.

    Both entries still require the same result, ticket fields, environment and
    two distinct QA approvals in the bridge. No fuzzy text equivalence.
    """
    procedure = ' '.join(str(row.get('procedure') or '').split())
    test = str(row.get('id_test') or '')
    if (str(row.get('_source_suite')) == 'NrtStandardSuiteTest'
            and str(row.get('_source_environment')) == 'qa'
            and test.startswith('[PRIVATE_CATALOG_ORDERING_PAGINATION_2]')
            and 'Example #4 | line: 54' in test
            and str(row.get('link_prod_bug') or '').strip() == 'https://pagopa.atlassian.net/browse/PIN-11313'):
        return re.sub(r'^Rieseguire in locale su QA (?=PRIVATE_CATALOG_ORDERING_PAGINATION_2\b)', 'Rieseguire in locale ', procedure)
    return procedure


def runtime_semantic_signature(test_id: str, error: str):
    """Guard newly normalized diagnostics against permissive legacy token masks.

    Compare complete nonframe diagnostics for scoped HTTP-contract and ordering
    assertions. All recognized runtime slots have already been canonicalized;
    unknown values, mutation values, error codes, HTTP expectations, JSON keys,
    types and alias relations remain observable. Unrecognized diagnostic types
    continue through the existing QA matcher unchanged.
    """
    lines = error.splitlines()
    if _contract_context(test_id, lines) is not None:
        return ('contract', tuple(('frame', m['method'], m['source']) if (m := _FRAME.match(line))
                                  else ('text', line.strip()) for line in lines if line.strip()))
    if test_id.startswith('[PRIVATE_CATALOG_ORDERING_PAGINATION_2]'):
        return ('order', tuple(line.strip() for line in lines
                               if line.strip() and not _FRAME.match(line)))
    if error.startswith('[RAE: raw internal marker collision]'):
        return ('collision', error)
    return None
