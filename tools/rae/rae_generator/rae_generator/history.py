"""Select the latest approved YAMLs already merged into develop."""
from pathlib import Path
import re
import yaml
from .qa_confirmation import is_qa_confirmed

SUITE_GENERAL = 'NrtStandardSuiteTest'
FILENAME = re.compile(r'^rae_(.+)_(\d{14})(?:_\d+)?\.yaml$')


def load_history_views(rae_dir: Path, suite: str, limit: int = 7, *,
                       archive_test_ids=(), archive_environment=None) -> tuple[list[dict], list[dict]]:
    """Return recent discovery history and a separate, durable QA evidence view.

    Archive rows are read only from the caller's approved develop snapshot.
    Older auto-matches and unconfirmed proposals never train the QA engine.
    """
    groups: dict[str, list[tuple[str, dict, str]]] = {suite: []}
    if suite != SUITE_GENERAL:
        groups[SUITE_GENERAL] = []
    if not rae_dir.exists():
        return [], []
    for path in rae_dir.glob('rae_*.yaml'):
        match = FILENAME.fullmatch(path.name)
        if not match:
            continue
        try:
            data = yaml.safe_load(path.read_text(encoding='utf-8'))
        except (yaml.YAMLError, OSError):
            continue
        if not isinstance(data, dict) or not isinstance(data.get('rae'), dict):
            continue
        target_suite = str(data['rae'].get('suite', ''))
        if target_suite not in groups:
            continue
        # Every historical file must originate from approved develop; the caller
        # is responsible for checkout of develop before calling this function.
        groups[target_suite].append((match.group(2), data, path.name))
    selected = []
    for items in groups.values():
        items.sort(key=lambda item: item[0], reverse=True)
        selected.extend(items[:limit])
    selected.sort(key=lambda item: item[0], reverse=True)
    def rows(reports):
        for _, report, source_file in reports:
            for key in ('ko', 'ko_know'):
                for entry in report.get(key, []) or []:
                    if isinstance(entry, dict) and entry.get('procedure') and entry.get('result'):
                        yield {**entry, '_source_environment': report['rae'].get('environment'),
                               '_source_file': source_file, '_source_suite': report['rae'].get('suite')}

    history = list(rows(selected))
    selected_files = {item[2] for item in selected}
    target_ids = {str(test).strip().casefold() for test in archive_test_ids}
    archived_reports = sorted((item for items in groups.values() for item in items
                               if item[2] not in selected_files), key=lambda item: item[0], reverse=True)
    archive = []
    for row in rows(archived_reports):
        if str(row.get('id_test', '')).strip().casefold() not in target_ids:
            continue
        if archive_environment is not None and row.get('_source_environment') != archive_environment:
            continue
        if not row.get('error_log') or not (str(row.get('link_prod_bug') or '').strip() or
                                           str(row.get('link_suite_bug') or '').strip()):
            continue
        if row.get('matching') and not is_qa_confirmed(row, approved_history=True):
            continue
        archive.append(row)
    return history, history + archive


def load_history(rae_dir: Path, suite: str, limit: int = 7) -> list[dict]:
    # Legacy discovery API keeps its original rolling-window semantics.
    return load_history_views(rae_dir, suite, limit)[0]
