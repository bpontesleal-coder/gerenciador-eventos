#!/usr/bin/env python3
"""Consulta a base publica OSV (https://osv.dev) para cada dependencia Maven do projeto.

Uso:  python3 Scripts/verificar-dependencias.py [arquivo-saida.md]
Pre-requisito: ter rodado "mvn dependency:list -DoutputFile=target/dependencias.txt -DincludeScope=runtime"
(o script Scripts/auditoria.sh faz isso). Precisa de acesso a internet.
"""
import json, re, sys, urllib.request

deps = []
with open("target/dependencias.txt", encoding="utf-8") as f:
    for linha in f:
        # formato: grupo:artefato:jar[:classificador]:versao:escopo (o JavaFX usa classificador)
        linha = re.sub(r"\x1b\[[0-9;]*m", "", linha)  # remove cores do terminal
        partes = linha.strip().split(" ")[0].split(":")
        if len(partes) in (5, 6) and partes[2] == "jar":
            deps.append((partes[0], partes[1], partes[-2], partes[-1]))

linhas = ["| Dependencia | Versao | Escopo | Vulnerabilidades conhecidas (OSV) |", "|---|---|---|---|"]
total = 0
nao_verificadas = 0
for g, a, v, escopo in deps:
    corpo = json.dumps({"package": {"name": f"{g}:{a}", "ecosystem": "Maven"}, "version": v}).encode()
    req = urllib.request.Request("https://api.osv.dev/v1/query", data=corpo,
                                 headers={"Content-Type": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            vulns = json.load(resp).get("vulns", [])
        ids = ", ".join(x["id"] for x in vulns) or "nenhuma"
        total += len(vulns)
    except Exception as e:  # sem internet, por exemplo
        ids = f"NAO VERIFICADO ({e.__class__.__name__})"
        nao_verificadas += 1
    linhas.append(f"| {g}:{a} | {v} | {escopo} | {ids} |")

saida = "\n".join(linhas) + f"\n\nTotal de vulnerabilidades encontradas: {total}\nDependencias nao verificadas (sem acesso a osv.dev): {nao_verificadas}\n"
print(saida)
if len(sys.argv) > 1:
    open(sys.argv[1], "w", encoding="utf-8").write(saida)
sys.exit(1 if total else (2 if nao_verificadas else 0))
