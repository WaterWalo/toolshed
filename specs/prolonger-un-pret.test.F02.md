# Test Scenarios: F-02 — Refuser une prolongation

**Source spec:** specs/prolonger-un-pret.md
**Scope:** F-02
**Generated:** 2026-12-20
**Status:** APPROVED — 2026-12-20

## Prerequisites

- [Principal_A] est un utilisateur autorisé qui a la permission d'écriture des prêts, sauf indication contraire.
- [Member_A] est un membre. Sauf indication contraire, il n'a aucun autre prêt.
- Toutes les dates sont en 2026 et toutes les heures au fuseau de Montréal.

### TS-02.01: Permission manquante

**Traces to:** F-02.1
**Category:** FAILURE
**Criticality:** HIGH

**GIVEN:**
- [Principal_B] n'a que la permission de lecture des prêts
- [Loan_A] est actif et à jour

**WHEN:**
- [Principal_B] demande la prolongation de [Loan_A]

**THEN:**
- la demande est refusée avec le statut 403 et le code `UNAUTHORIZED`
- [Loan_A] n'est pas modifié

### TS-02.02: Permission manquante sur un prêt inconnu

**Traces to:** F-02.1
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Principal_B] n'a que la permission de lecture des prêts
- [Loan_Unknown] ne correspond à aucun prêt

**WHEN:**
- [Principal_B] demande la prolongation de [Loan_Unknown]

**THEN:**
- la réponse est identique à celle de TS-02.01 : statut 403 et code `UNAUTHORIZED`

**NOTES:** Un 404 révélerait à un appelant non autorisé quels prêts existent.

### TS-02.03: Prêt inconnu

**Traces to:** F-02.2
**Category:** FAILURE
**Criticality:** HIGH

**GIVEN:**
- [Loan_Unknown] ne correspond à aucun prêt

**WHEN:**
- [Principal_A] demande sa prolongation

**THEN:**
- la demande est refusée avec le statut 404 et le code `LOAN_NOT_FOUND`
- aucun prêt n'est créé

### TS-02.04: Prêt déjà retourné

**Traces to:** F-02.3
**Category:** FAILURE
**Criticality:** HIGH

**GIVEN:**
- [Loan_A], dû le 24 mars, a été retourné le 18 mars

**WHEN:**
- [Principal_A] demande sa prolongation le 20 mars

**THEN:**
- la demande est refusée avec le statut 409 et le code `LOAN_ALREADY_RETURNED`

### TS-02.05: Prêt en retard dès minuit

**Traces to:** F-02.4 x SC-02
**Category:** BOUNDARY
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, dû le 24 mars

**WHEN:**
- [Principal_A] demande sa prolongation le 25 mars à 0 h

**THEN:**
- la demande est refusée avec le statut 409 et le code `LOAN_OVERDUE`

**NOTES:** Forme une paire avec TS-01.03, accepté deux heures plus tôt.

### TS-02.06: Un autre prêt du membre est en retard

**Traces to:** F-02.5
**Category:** FAILURE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a deux prêts actifs : [Loan_A], dû le 7 avril, et [Loan_B], sur un autre article, dû le 24 mars

**WHEN:**
- [Principal_A] demande la prolongation de [Loan_A] le 26 mars

**THEN:**
- la demande est refusée avec le statut 409 et le code `MEMBER_HAS_OVERDUE_LOAN`
- le message dit que le membre ne peut ni emprunter ni prolonger

**NOTES:** Le même message est montré pour un emprunt refusé.

### TS-02.07: Les prêts qui ne bloquent pas

**Traces to:** F-02.6
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a [Loan_A], actif et dû le 7 avril, et [Loan_B], dû le 10 mars et retourné en retard le 12 mars
- [Member_A] a aussi [Loan_D], actif et dû le 26 mars, le jour même de la demande
- [Member_B] a [Loan_C], actif et en retard

**WHEN:**
- [Principal_A] demande la prolongation de [Loan_A] le 26 mars

**THEN:**
- la prolongation est acceptée et [Loan_A] est dû le 21 avril

**NOTES:** [Loan_D] n'est pas encore en retard : un prêt l'est seulement à partir du lendemain de sa date de retour.

### TS-02.08: Limite atteinte

**Traces to:** F-02.7
**Category:** BOUNDARY
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, dû le 21 avril, déjà prolongé 2 fois

**WHEN:**
- [Principal_A] demande une 3e prolongation le 15 avril

**THEN:**
- la demande est refusée avec le statut 409 et le code `LOAN_RENEWAL_LIMIT_REACHED`

### TS-02.09: Plusieurs refus s'appliquent

**Traces to:** F-02.8
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est déjà prolongé 2 fois, et se trouve dans un des cas suivants :
  - cas A : il est retourné, et [Loan_B] du même membre est en retard
  - cas B : il est en retard, et le membre n'a pas d'autre prêt en retard
  - cas C : il est en retard, et [Loan_B] du même membre l'est aussi
  - cas D : il est à jour, et [Loan_B] du même membre est en retard

**WHEN:**
- [Principal_A] demande la prolongation de [Loan_A]

**THEN:**
- cas A : la demande est refusée avec le code `LOAN_ALREADY_RETURNED`
- cas B : la demande est refusée avec le code `LOAN_OVERDUE`
- cas C : la demande est refusée avec le code `LOAN_OVERDUE`
- cas D : la demande est refusée avec le code `MEMBER_HAS_OVERDUE_LOAN`

**NOTES:** Chaque cas est un test distinct. Le comportement vérifié est le même : l'ordre des refus.

### TS-02.10: Un refus ne change rien

**Traces to:** SC-03
**Category:** CONSTRAINT VALIDATION
**Criticality:** HIGH

**GIVEN:**
- un prêt dans chacune des situations de TS-02.04, TS-02.05, TS-02.06 et TS-02.08

**WHEN:**
- [Principal_A] demande sa prolongation, qui est refusée, puis le prêt est relu

**THEN:**
- la date de retour, le nombre de prolongations, le statut et l'heure de retour sont les mêmes qu'avant la demande

## Coverage Summary

- **F-02.1** -> TS-02.01, TS-02.02 — Failure, Edge Case
- **F-02.2** -> TS-02.03 — Failure
- **F-02.3** -> TS-02.04 — Failure
- **F-02.4** -> TS-02.05 — Boundary
- **F-02.5** -> TS-02.06 — Failure
- **F-02.6** -> TS-02.07 — Edge Case
- **F-02.7** -> TS-02.08 — Boundary
- **F-02.8** -> TS-02.09 — Edge Case
- **SC-03** -> TS-02.10 — Constraint Validation

**Total spec scenarios in scope:** 8
**Total test scenarios generated:** 10
**Expansion ratio:** 1.3

### Gaps
- F-02.2 mentionne un prêt supprimé. Aucune opération ne supprime un prêt : ce cas n'est pas observable de l'extérieur.

### Glossary Gaps
- Aucun de plus que ceux de F-01.
