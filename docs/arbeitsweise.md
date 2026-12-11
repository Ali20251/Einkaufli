# Arbeitsweise

## Aufgabenverteilung

Wir planen die Arbeit mit GitHub-Issues. Jedes Issue hat eine verantwortliche Person und gehört zu einem Service oder Thema.

| Ali | Fabian |
|---|---|
| discovery, gateway (inkl. Authentisierung) | product-service |
| cart-service | inventory-service |
| order-service | delivery-service, Fallback-Test |
| e2e-tests, `docs/testing.md` | frontend, docker-compose, Monitoring |

Die Dokumentation (`README.md`, `docs/architektur.md`, `docs/arbeitsweise.md`) schreiben wir gemeinsam. Beide tragen etwa gleich viel zu Code und Tests bei.

## Git-Workflow

- Jede Person committet mit eigenem Git-Namen und eigener E-Mail-Adresse. Bei Pair-Programming nutzen wir `Co-authored-by:`.
- Wir arbeiten auf Feature-Branches (`feature/<service-oder-thema>`) und mergen per Pull-Request in `main`.
- Die jeweils andere Person reviewt den PR vor dem Merge. Keine Squash-Merges.
- Auf `main` kommt nur Code, bei dem `./mvnw verify` grün ist.
- Wir committen regelmässig in kleinen Schritten.

## Einsatz von KI-Agenten

- Projektregeln stehen in `AGENTS.md` im Repository (Tech-Stack, Paketstruktur, Namenskonventionen, "keine Tests ändern ohne Begründung").
- Für Fachlogik schreiben wir zuerst selbst einen Test, der rot ist. Erst dann lassen wir die KI die Implementierung schreiben.
- Die KI bekommt jeweils eine klar abgegrenzte Aufgabe aus einem Issue, nicht den ganzen Service auf einmal.
- Teile, die mit KI entstanden sind, halten wir in `docs/testing.md` fest, zusammen mit den Tests, die sie prüfen.

## Qualitätssicherung

- Jede Assertion in KI-generierten Tests lesen wir selbst. Tests ohne sinnvolle Assertion oder reine Mock-Tests löschen oder verbessern wir.
- Ändert die KI einen bestehenden Test, begründen wir das in der Commit-Nachricht.
- Gegenprobe: Wir bauen absichtlich einen Fehler ein (z. B. falsche Summe im Warenkorb) und prüfen, dass ein Test rot wird.
- Im Review muss die reviewende Person den Code erklären können, bevor sie merged. So kennen beide den ganzen Code für das Code-Gespräch.
