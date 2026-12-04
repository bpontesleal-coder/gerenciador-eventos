#!/usr/bin/env python3
"""Gera Docs/relatorios/resumo-execucao.md a partir dos relatórios REAIS do Surefire e do JaCoCo.
Uso (após Scripts/testes.sh):  python3 Scripts/resumo-relatorios.py > Docs/relatorios/resumo-execucao.md"""
import csv, glob, re, datetime
from collections import defaultdict
print("# Resumo da execução real dos testes e da cobertura\n")
print(f"Gerado em {datetime.datetime.now():%d/%m/%Y %H:%M} a partir de `mvn clean verify` (Scripts/testes.sh).\n")
print("| Classe de teste | Testes | Falhas | Erros | Ignorados | Tempo (s) |\n|---|---|---|---|---|---|")
T = [0, 0, 0, 0]
for f in sorted(glob.glob('target/surefire-reports/TEST-*.xml')):
    h = open(f, encoding='utf-8').read(4000)
    tag = re.search(r'<testsuite[^>]*>', h).group(0)
    g = lambda k: re.search(r'\b' + k + r'="([^"]*)"', tag).group(1)
    v = [int(g('tests')), int(g('failures')), int(g('errors')), int(g('skipped'))]
    T = [a + b for a, b in zip(T, v)]
    print(f"| {g('name').replace('br.edu.prj.eventos.', '')} | {v[0]} | {v[1]} | {v[2]} | {v[3]} | {g('time')} |")
print(f"| **Total** | **{T[0]}** | **{T[1]}** | **{T[2]}** | **{T[3]}** | |\n")
r = list(csv.DictReader(open('target/site/jacoco/jacoco.csv', encoding='utf-8')))
p = defaultdict(lambda: [0, 0, 0, 0])
for x in r:
    a = p[x['PACKAGE']]
    a[0] += int(x['LINE_MISSED']); a[1] += int(x['LINE_COVERED'])
    a[2] += int(x['BRANCH_MISSED']); a[3] += int(x['BRANCH_COVERED'])
print("## Cobertura JaCoCo por pacote\n\n| Pacote | Linhas | Ramos (branches) |\n|---|---|---|")
tot = [0, 0, 0, 0]
pct = lambda c, t: f"{100 * c / max(1, t):.1f}% ({c}/{t})"
for k, v in sorted(p.items()):
    tot = [a + b for a, b in zip(tot, v)]
    print(f"| {k} | {pct(v[1], v[0] + v[1])} | {pct(v[3], v[2] + v[3])} |")
print(f"| **Total** | **{pct(tot[1], tot[0] + tot[1])}** | **{pct(tot[3], tot[2] + tot[3])}** |\n")
print("## Classes com menor cobertura de linhas\n\n| Classe | Linhas cobertas |\n|---|---|")
for x in sorted(r, key=lambda x: int(x['LINE_COVERED']) / max(1, int(x['LINE_COVERED']) + int(x['LINE_MISSED'])))[:12]:
    c = int(x['LINE_COVERED']); t = c + int(x['LINE_MISSED'])
    print(f"| {x['PACKAGE'].split('.')[-1]}.{x['CLASS']} | {pct(c, t)} |")
