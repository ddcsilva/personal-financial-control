#!/usr/bin/env python3
"""Consulta local da caixa de desenvolvimento do PFC, sem publicar a porta SMTP ou HTTP."""
import json
from pathlib import Path
import subprocess
import sys
from urllib.parse import quote


compose = ["docker", "compose"]
if sys.argv[1:2] == ["--demo"]:
    compose.extend(["--env-file", "demo.env"])
    del sys.argv[1]


def mailpit(caminho):
    return json.loads(subprocess.check_output(
        compose + ["exec", "-T", "web", "curl", "-fsS",
         "http://mail:8025/api/v1/" + caminho],
        cwd=Path(__file__).resolve().parent.parent,
    ))


def main():
    if len(sys.argv) != 2:
        sys.exit("Uso: python3 docker/ultimo-email.py [--demo] email@example.test")
    email = sys.argv[1].lower()
    inicio = 0
    while True:
        caixa = mailpit("messages?start=%d&limit=50" % inicio)
        for item in caixa["messages"]:
            if (item["Subject"] == "Redefinir senha do PFC" and
                    any(p["Address"].lower() == email for p in item["To"])):
                print(mailpit("message/" + quote(item["ID"], safe=""))["Text"])
                return
        if not caixa["messages"] or inicio + len(caixa["messages"]) >= caixa["total"]:
            sys.exit("Não há mensagem de recuperação para este e-mail no Mailpit local.")
        inicio += len(caixa["messages"])


if __name__ == "__main__":
    main()
