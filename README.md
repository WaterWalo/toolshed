# Toolshed

Backend Kotlin / Spring Boot pour une bibliothèque de prêt d'outils (tool-lending library).

L'horloge de l'application est sur `America/Montreal`.

```
./gradlew test
./gradlew ktlintFormat
```

---

## Le domaine

Trois objets principaux, chacun dans son propre package:

| Objet | Type | Ce que c'est |
|---|---|---|
| Membre (member) | `Member` | La personne inscrite à la bibliothèque. |
| Article empruntable (loanable item) | `LoanableItem` | Un outil du catalogue. |
| Prêt (loan) | `Loan` | Le lien entre un membre et un article emprunté. |

---

## L'architecture

Une architecture hexagonale simple, découpée par domaine (`loan`, `item`, `member`), plus `security`,
`config` et `lib`.

```
api  ──►  usecases  ──►  domain  ◄──  infra
                          ▲
                       security
```

- **`domain/`** — le cœur: les objets d'affaires et les interfaces de persistance.
- **`usecases/`** — une classe par opération d'affaires.
- **`api/`** — les controllers HTTP et les DTO.
- **`infra/`** — les implémentations de persistance (en mémoire).
- **`security/`** — les permissions.
- **`lib/`** — le code partagé et les fixtures de test.
