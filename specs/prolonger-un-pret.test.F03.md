# Test Scenarios: F-03 — Montrer le nombre de prolongations

**Source spec:** specs/prolonger-un-pret.md
**Scope:** F-03
**Generated:** 2026-12-20
**Status:** APPROVED — 2026-12-20

## Prerequisites

- [Principal_A] est un utilisateur autorisé qui a les permissions de lecture et d'écriture des prêts.
- [Member_A] est un membre sans prêt en retard, sauf indication contraire.
- Toutes les dates sont en 2026.

### TS-03.01: Un nouveau prêt n'a aucune prolongation

**Traces to:** F-03.1
**Category:** HAPPY PATH
**Criticality:** BLOCKING

**GIVEN:**
- [Member_A] et [Item_A] permettent un emprunt

**WHEN:**
- [Principal_A] crée le prêt

**THEN:**
- la réponse montre `renewalCount` égal à 0

### TS-03.02: La liste des prêts du membre

**Traces to:** F-03.2
**Category:** HAPPY PATH
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a [Loan_A], dû le 7 avril après 1 prolongation, et [Loan_B], dû le 30 mars et jamais prolongé

**WHEN:**
- [Principal_A] liste les prêts de [Member_A]

**THEN:**
- [Loan_A] montre `renewalCount` égal à 1 et la date de retour du 7 avril
- [Loan_B] montre `renewalCount` égal à 0 et la date de retour du 30 mars

### TS-03.03: Le retour d'un prêt prolongé

**Traces to:** F-03.2
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, dû le 7 avril après 1 prolongation

**WHEN:**
- [Principal_A] enregistre le retour de [Loan_A] le 30 mars

**THEN:**
- la réponse montre un prêt retourné, `renewalCount` égal à 1 et la date de retour du 7 avril

### TS-03.04: Le retour garde son comportement habituel

**Traces to:** IMPLICIT — décision D-05
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est déjà retourné

**WHEN:**
- [Principal_A] enregistre son retour une deuxième fois

**THEN:**
- la demande est refusée avec le statut 409 et le code `LOAN_ALREADY_RETURNED`
- la première heure de retour est conservée

### TS-03.05: Deux retours au même instant

**Traces to:** SC-06
**Category:** CONSTRAINT VALIDATION
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, dû le 24 mars

**WHEN:**
- deux retours de [Loan_A] arrivent au même instant, le 20 mars, à des heures de retour différentes
- la deuxième demande commence alors que la première a déjà lu [Loan_A] et n'a pas encore enregistré sa modification
- les deux demandes sont distinctes : elles portent le même identifiant de prêt, sans rien partager d'autre

**THEN:**
- un seul est accepté, l'autre est refusé avec le statut 409 et le code `LOAN_ALREADY_RETURNED`
- relu ensuite, le prêt porte l'heure de retour du retour accepté

**NOTES:** Même définition de « au même instant » que dans les scénarios de F-01.

### TS-03.06: Le retour d'un prêt en retard reste permis

**Traces to:** IMPLICIT — décision D-05
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a deux prêts actifs et en retard : [Loan_A], dû le 24 mars, et [Loan_B], dû le 26 mars

**WHEN:**
- [Principal_A] enregistre le retour de [Loan_A] le 30 mars

**THEN:**
- le retour est accepté et le prêt porte son heure de retour
- la date de retour prévue reste le 24 mars

**NOTES:** Les refus pour retard visent la prolongation seulement. Sinon, le membre ne pourrait plus régler son retard.

## Coverage Summary

- **F-03.1** -> TS-03.01 — Happy Path
- **F-03.2** -> TS-03.02, TS-03.03 — Happy Path, Edge Case
- **D-05** -> TS-03.04, TS-03.06 — Edge Case
- **SC-06** -> TS-03.05 — Constraint Validation. Voir aussi TS-01.05 à TS-01.07.

**Total spec scenarios in scope:** 2
**Total test scenarios generated:** 6
**Expansion ratio:** 3.0

### Gaps
- La réponse à une prolongation montre aussi `renewalCount` : couvert par TS-01.01.

### Glossary Gaps
- Aucun de plus que ceux de F-01.
