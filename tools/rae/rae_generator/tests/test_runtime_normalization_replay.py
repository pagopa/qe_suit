import base64
import json
from pathlib import Path

import pytest
import yaml

from rae_generator.qa_runtime_normalization import (
    normalize_runtime_log, runtime_semantic_signature, equivalent_procedure,
)
from rae_generator.history import load_history, load_history_views
from rae_generator.qa_confirmation import analysis_digest

SUITE = 'NrtStandardSuiteTest'
UUID1 = 'a4d9134b-5314-40cc-8ef0-9106e80b1aef'
UUID2 = 'b7d9134b-5314-40cc-8ef0-9106e80b1aef'
UUID3 = 'c7d9134b-5314-40cc-8ef0-9106e80b1aef'
UUID4 = 'd7d9134b-5314-40cc-8ef0-9106e80b1aef'
NIL = '00000000-0000-0000-0000-000000000000'
BASE = 'it.pagopa.infrastructure.contract.http.'
ORDER = '[PRIVATE_CATALOG_ORDERING_PAGINATION_2] Ordinamenti [Examples: (senza nome) | Example #4 | line: 54]'


def contract(*, modern=False, operation='BffEServiceContractTest::createEService',
             target='/isSignalHubEnabled', scenario='REPLACED_WITH_NULL', mutation='null',
             payload=None, response=None, path=None, expected=200, actual=400, extra_frame=''):
    test = f'{operation}::[payload] {scenario} @ {target}'
    payload = {'name': 'eservice-ABC123xyz' if not modern else 'eservice-XYZ123abc',
               'isSignalHubEnabled': None} if payload is None else payload
    response = {'correlationId': UUID2 if modern else UUID1, 'status': actual,
                'errors': [{'code': '008-9999', 'detail': 'Expected boolean, received null'}]} if response is None else response
    builder = 96 if modern else 94
    outer = [f'\tat {BASE}HttpContractFailureDiagnostics.enrich(HttpContractFailureDiagnostics.java:22)',
             f'\tat {BASE}HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:61)',
             f'\tat {BASE}HttpContractInvocationBuilder.lambda$toDynamicTest$0(HttpContractInvocationBuilder.java:{builder})']
    if modern:
        outer += [f'\tat {BASE}ScenarioExecutable.execute(ScenarioExecutable.java:23)',
                  '\tat java.base/java.util.concurrent.ForkJoinTask.doExec(ForkJoinTask.java:373)']
    else:
        outer += ['\tat java.base/java.util.Optional.ifPresent(Optional.java:178)',
                  '\tat java.base/java.util.concurrent.ForkJoinTask.awaitDone(ForkJoinTask.java:436)',
                  '\tat java.base/java.util.concurrent.ForkJoinTask.join(ForkJoinTask.java:670)']
    outer += ['\tat java.base/java.util.concurrent.ForkJoinWorkerThread.run(ForkJoinWorkerThread.java:165)']
    if extra_frame:
        outer += [extra_frame]
    inner = ['\tat org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)',
             '\tat io.restassured.internal.ResponseSpecificationImpl$HamcrestAssertionClosure.validate(ResponseSpecificationImpl.groovy:516)']
    if not modern:
        inner += ['\tat org.codehaus.groovy.vmplugin.v8.IndyInterface.fromCache(IndyInterface.java:344)']
    inner += ['\tat io.restassured.internal.ResponseSpecificationImpl.statusCode(ResponseSpecificationImpl.groovy:139)',
              f'\tat {BASE}DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0(DefaultHttpContractPolicy.java:61)',
              f'\tat {BASE}HttpContractRuntimeCaseExecutor.execute(HttpContractRuntimeCaseExecutor.java:59)']
    return test, '\n'.join(['java.lang.AssertionError: HTTP contract expectation failed',
                            '- scope: PAYLOAD', '- scenario: ' + scenario, '- targetPath: ' + target,
                            '- mutationKind: REPLACE', '- mutationValue: ' + mutation,
                            '- expectationOrigin: INFERRED_VALID', f'- responseStatus: {actual}',
                            '- responseBody: ' + json.dumps(response, separators=(',', ':')),
                            '- payload: ' + json.dumps(payload, separators=(',', ':')),
                            '- pathParams: ' + json.dumps(path, separators=(',', ':')),
                            *outer, 'Caused by: java.lang.AssertionError: 1 expectation failed.',
                            f'Expected status code <{expected}> but was <{actual}>.', '',
                            *inner, f'\t... {8 if modern else 13} more']) + '\n'


def canonical(**kwargs):
    test, log = contract(**kwargs)
    return normalize_runtime_log(test, log)


def row(test, log, source, ticket='https://example.test/BUG-1', matching=None):
    entry = {'id_test': test, 'error_log': log, 'procedure': 'Reproduce the error',
             'result': 'Expected and actual HTTP differ', 'link_prod_bug': ticket,
             'link_suite_bug': '', '_source_file': source, '_source_suite': SUITE,
             '_source_environment': 'qa'}
    if matching is not None:
        entry['matching'] = matching
    return entry


def test_runtime_stack_and_elision_are_canonical_but_unknown_frames_survive():
    old = canonical()
    new = canonical(modern=True)
    assert old == new
    assert 'ELIDED_FRAMES' in new
    assert 'DefaultHttpContractPolicy$BuilderImpl.lambda$successStatus$0' in new
    assert canonical(modern=True, extra_frame='\tat app.Domain.fail(Domain.java:42)') != old
    assert canonical(modern=True, expected=404) != old
    assert '... 7 more' in normalize_runtime_log('plain', 'message\n... 7 more')
    assert '... 7 more' in normalize_runtime_log('plain', 'error\n\tat app.Foo.run(Foo.java:1)\nmessage\n... 7 more')


def test_fixture_alias_preserves_nil_mutation_and_cross_field_identity():
    kw = dict(target='/eserviceId', scenario='REPLACED_WITH_NIL_UUID', mutation=NIL)
    old = canonical(**kw, payload={'eserviceId': NIL, 'descriptorId': UUID1},
                    path={'descriptorId': UUID1}, response={'id': UUID1, 'correlationId': UUID3, 'status': 400})
    new = canonical(**kw, modern=True, payload={'eserviceId': NIL, 'descriptorId': UUID2},
                    path={'descriptorId': UUID2}, response={'id': UUID2, 'correlationId': UUID4, 'status': 400})
    assert old == new and NIL in old
    assert canonical(**kw, modern=True, payload={'eserviceId': UUID2, 'descriptorId': UUID2},
                     path={'descriptorId': UUID2}, response={'id': UUID2, 'correlationId': UUID4, 'status': 400}) != old
    assert canonical(**kw, modern=True, payload={'eserviceId': NIL, 'descriptorId': UUID2},
                     path={'descriptorId': UUID2}, response={'id': UUID3, 'correlationId': UUID4, 'status': 400}) != old


def test_error_code_json_shape_and_policy_remain_invariant():
    test, old = contract()
    normal = normalize_runtime_log(test, old)
    assert runtime_semantic_signature(test, normal) == runtime_semantic_signature(test, canonical(modern=True))
    for changed in [canonical(modern=True, expected=404),
                    canonical(modern=True, response={'status':400, 'errors':[{'code':'008-0000'}]}),
                    canonical(modern=True, payload={'name':'eservice-XYZ123abc','isSignalHubEnabled':False}),
                    canonical(modern=True, payload={'name':'eservice-XYZ123abc','isSignalHubEnabled':None,'newKey':1})]:
        assert runtime_semantic_signature(test, normal) != runtime_semantic_signature(test, changed)
    assert '__RAE_RUNTIME_' in normal
    assert normalize_runtime_log(test, normal).startswith('[RAE: raw internal marker collision]')


def test_numeric_fixture_only_at_proven_nonmutated_integer_paths():
    op = 'BffEServiceContractTest::updateDraftDescriptorTemplateInstance'
    def make(v, *, target='/attributes', modern=False):
        return canonical(operation=op, target=target, modern=modern,
                         payload={'attributes':None,'asyncExchangeProperties': {'responseTime':v, 'maxResultSet':123}})
    assert make(500) == make(9000, modern=True)
    assert make(500) != make(0, modern=True)
    assert make(500) != make(-10, modern=True)
    assert make(500) != make('500', modern=True)
    assert make(500) != make(10001, modern=True)
    assert make(500, target='/asyncExchangeProperties/responseTime') != make(9000, target='/asyncExchangeProperties/responseTime', modern=True)


def test_public_key_fixture_only_valid_rsa_and_not_mutation_target():
    from cryptography.hazmat.primitives import serialization
    from cryptography.hazmat.primitives.asymmetric import rsa
    def generate():
        pem = rsa.generate_private_key(public_exponent=65537, key_size=2048).public_key().public_bytes(
            serialization.Encoding.PEM, serialization.PublicFormat.SubjectPublicKeyInfo)
        return base64.b64encode(pem).decode()
    a, b = generate(), generate()
    def make(key, target='/alg', modern=False):
        return canonical(operation='BffClientContractTest::createKey', target=target,
                         modern=modern, payload={'key':key,'alg':None})
    assert make(a) == make(b, modern=True)
    assert make(a) != make('not-a-public-key', modern=True)
    assert make(a, '/key') != make(b, '/key', modern=True)


def order_log(actual, expected):
    return ('org.opentest4j.AssertionFailedError: [Relative e-service order across catalog pages]\n'
            'Expecting actual:\n  [' + ',\n  '.join(actual) + ']\n'
            'to contain exactly (and in same order):\n  [' + ',\n  '.join(expected) + ']\n'
            'but there were differences at these indexes:\n' + '\n'.join(
                f'  - element at index {i}: expected "{e}" but was "{a}"'
                for i,(a,e) in enumerate(zip(actual, expected)) if a != e) +
            '\n\tat app.Catalog.scan(Catalog.java:162)\n')


def test_order_permutation_not_missing_duplicate_or_unrelated_assertion():
    old = normalize_runtime_log(ORDER, order_log([UUID1,UUID3,UUID2], [UUID1,UUID2,UUID3]))
    new = normalize_runtime_log(ORDER, order_log([UUID3,UUID1,UUID2], [UUID1,UUID2,UUID3]))
    assert old == new and 'wrong relative order' in old
    for actual in ([UUID3, UUID1, UUID1], [UUID3, UUID1, UUID4], [UUID1,UUID2]):
        assert normalize_runtime_log(ORDER, order_log(actual, [UUID1,UUID2,UUID3])) != old
    assert normalize_runtime_log('OTHER', order_log([UUID1,UUID3,UUID2], [UUID1,UUID2,UUID3])) != old


def test_archive_only_restores_approved_relevant_rows(tmp_path):
    test, log = contract()
    manual = row(test, log, 'old')
    approved = row(test, log, 'approved', matching={'status':'pending_confirmation'})
    approved['matching']['proposed_digest'] = analysis_digest(approved)
    auto = row(test, log, 'auto', matching={'status':'auto_matched'})
    unconfirmed = row(test, log, 'unconfirmed', matching={'status':'pending_confirmation','proposed_digest':'wrong'})
    irrelevant = row('OTHER', log, 'other')
    def save(day, entries, env='qa'):
        p = tmp_path / f'rae_{SUITE}_202612{day:02d}010000.yaml'
        p.write_text(yaml.safe_dump({'rae':{'suite':SUITE,'environment':env},'ko':entries}), encoding='utf-8')
        return p.name
    names = [save(1,[manual]), save(2,[approved]), save(3,[auto]), save(4,[unconfirmed]),
             save(5,[irrelevant]), save(6,[manual], 'dev'), save(7,[])]
    recent, qa = load_history_views(tmp_path, SUITE, limit=1, archive_test_ids=[test], archive_environment='qa')
    assert recent == load_history(tmp_path, SUITE, limit=1) == []
    assert {r['_source_file'] for r in qa} == set(names[:2])


def test_bridge_two_independent_approvals_and_conflicting_ticket_are_preserved():
    from rae_generator.qa_invariant_bridge import build_learning, evaluate
    test, old = contract()
    _, current = contract(modern=True)
    a = row(test, old, 'r1')
    b = row(test, old, 'r2')
    engine, candidates = build_learning([a])
    assert evaluate(engine,candidates,test,current,SUITE)[0] == 'proposed'
    engine, candidates = build_learning([a,b])
    status, _, _ = evaluate(engine,candidates,test,current,SUITE)
    assert status == 'known'
    _, changed = contract(modern=True,expected=404)
    assert evaluate(engine,candidates,test,changed,SUITE)[0] != 'known'
    conflict = row(test,old,'r3','https://example.test/BUG-2')
    engine,candidates = build_learning([a,b,conflict])
    assert evaluate(engine,candidates,test,current,SUITE)[0] != 'known'


def test_explicit_redaction_equivalence_does_not_apply_to_other_cases():
    a = row(ORDER, 'log', 'r1', ticket='https://pagopa.atlassian.net/browse/PIN-11313')
    a['procedure'] = 'Rieseguire in locale su QA PRIVATE_CATALOG_ORDERING_PAGINATION_2 per verificare'
    b = {**a, 'procedure': a['procedure'].replace(' su QA','')}
    assert equivalent_procedure(a) == equivalent_procedure(b)
    assert equivalent_procedure({**a,'_source_environment':'dev'}) != equivalent_procedure(b)
    assert equivalent_procedure({**a,'link_prod_bug':'https://example.test/other'}) != equivalent_procedure(b)
