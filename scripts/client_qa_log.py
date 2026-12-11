"""Compare Forge diagnostics while retaining mod IDs, resource IDs and exception causes."""
import re
from collections import Counter

HEADER = re.compile(r"^\[\d\d:\d\d:\d\d\] \[[^\]]*/(WARN|ERROR|FATAL)\]: (.*)")
EXCEPTION = re.compile(r"^(?:Caused by: |Suppressed: )?(?:[\w$]+\.)+[\w$]*(?:Error|Exception)(?::|$)")
RESOURCE = re.compile(r"^\s+(?:[a-z_][\w.-]*:)[\w./-]+\s*$")


def stable(text):
    text = re.sub(r"@[0-9a-fA-F]{4,}\b", "@<object>", text)
    text = re.sub(r"0x[0-9a-fA-F]{6,}\b", "<address>", text)
    text = re.sub(r"\b[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}\b", "<uuid>", text)
    text = re.sub(r"('CompatSample'/)\d+", r"\1<entity>", text)
    text = re.sub(r"(Handler \(icyllis\.modernui\.core\.Handler\) )\{[0-9a-fA-F]+\}", r"\1{object}", text)
    text = re.sub(r"\b\d+(?:\.\d+)? (?=seconds?\b|s\b)", "<duration> ", text)
    return text.strip()


# A network timeout is informational only for these optional external lookups.
# Keep the operation and its cause in the same Forge event to avoid hiding mod errors.
EXTERNAL_LOOKUP = re.compile(
    r"patreon|sponsor|yggdrasil|(?:profile properties|profile textures)|"
    r"(?:fetch|load|download|request).*?(?:player skin|skin texture|authentication server|"
    r"sessionserver\.mojang\.com|textures\.minecraft\.net)|checking versions:",
    re.IGNORECASE,
)
TIMEOUT = re.compile(r"SocketTimeoutException|HttpTimeoutException|\btim(?:e|ed)[ -]?out\b", re.I)


def scan_log(path):
    counts = Counter()
    locations = {}
    optional_timeouts = Counter()
    event = []
    context = None
    timeout = False

    def finish():
        for key, number in event:
            counts[key] += 1
            locations.setdefault(key, number)
            if timeout and context and not context.startswith("FATAL ") and EXTERNAL_LOOKUP.search(context):
                optional_timeouts[key] += 1
        event.clear()

    with path.open(errors="replace") as source:
        for number, line in enumerate(source, 1):
            if line.startswith("["):
                finish()
                context = None
                timeout = False
            record = HEADER.match(line)
            if record:
                context = record[1] + " " + stable(record[2])
                event.append((context, number))
            elif "Throwable:printStackTrace:" in line and EXCEPTION.match(line.split("]: ")[-1].strip()):
                event.append(("EXCEPTION " + stable(line.split("]: ")[-1]), number))
            elif context and (EXCEPTION.match(line.strip()) or RESOURCE.fullmatch(line.rstrip())):
                event.append((context + " | " + stable(line), number))
            if context and TIMEOUT.search(line):
                timeout = True
    finish()
    return counts, locations, optional_timeouts


def diagnostics(path):
    counts, locations, _ = scan_log(path)
    return counts, locations


def compare_round(log, game, started, baseline, smoke_passed):
    """Freeze this round's evidence before another launch can rotate game logs."""
    import json
    import os
    import shutil
    from pathlib import Path

    counts, locations, optional_timeouts = scan_log(log)
    if smoke_passed:
        counts = counts - optional_timeouts
    expected = baseline["diagnostics"]
    unseen = {k: locations[k] for k in counts if k not in expected}
    surges = {k: [expected[k], v] for k, v in counts.items()
              if k in expected and v > max(expected[k] * 3, expected[k] + 10)}
    output = log.read_text(errors="replace")
    failures = []
    for slot in ("bracelet", "pinkki"):
        if f"PKQA_CURIOS pinkkicore:counter_bracelet {slot} true" not in output:
            failures.append(f"Curios {slot}")
    material = re.search(r"PKQA_TETRA ([^\n]*)", output)
    found = set(material[1].strip().split(",")) if material else set()
    failures.extend(sorted(set(baseline["tetra"]) - found))
    if "PKQA_GUIDE_TARGET pinkkicore:guide_book" not in output:
        failures.append("手册图标未命中")
    after = re.search(r"PKQA_GUIDE_AFTER_CLICK (\S+)", output)
    if not after or after[1] not in {"GuideScreen", "RecipesGui"}:
        failures.append("手册点击后的界面异常")
    evidence = Path(baseline["evidence"]) / log.stem
    evidence.mkdir(parents=True, exist_ok=False)
    os.link(log, evidence / "client.log")
    for src in (game / "logs/kubejs").glob("*.log"):
        shutil.copy2(src, evidence / ("kubejs-" + src.name))
    shots = []
    for src in sorted((game / "screenshots").glob("pkqa-*.png")):
        if src.stat().st_mtime_ns >= started:
            os.link(src, evidence / src.name)
            shots.append(src.name)
    crashes = []
    for src in (game / "crash-reports").glob("*.txt"):
        if src.stat().st_mtime_ns >= started:
            shutil.copy2(src, evidence / src.name)
            crashes.append(src.name)
    passed = smoke_passed and not (unseen or surges or failures or crashes)
    report = dict(passed=passed, smoke_passed=smoke_passed, new_diagnostics=unseen,
                  external_timeouts=dict(optional_timeouts), increased_counts=surges, checks_failed=failures, crashes=crashes,
                  tetra=sorted(found), screenshots=shots)
    (evidence / "result.json").write_text(json.dumps(report, indent=2, ensure_ascii=False))
    print(f"本轮{'通过' if passed else '停测'}，证据 {evidence}", flush=True)
    return 0 if passed else 1
