# Test Scenarios: F-01 — Prolonger un prêt

**Source spec:** specs/prolonger-un-pret.md
**Scope:** F-01
**Generated:** 2026-12-20
**Status:** APPROVED — 2026-12-20

## Prerequisites

- [Principal_A] est un utilisateur autorisé qui a la permission d'écriture des prêts.
- [Member_A] est un membre sans aucun prêt en retard.
- Toutes les dates sont en 2026 et toutes les heures au fuseau de Montréal, sauf indication contraire.
- « Au même instant » veut dire que les deux demandes se croisent à coup sûr, à chaque exécution. Les lancer ensemble
  ne suffit pas : elles se croisent rarement, et le test réussirait même sans protection.

### TS-01.01: Première prolongation

**Traces to:** F-01.1
**Category:** HAPPY PATH
**Criticality:** BLOCKING

**GIVEN:**
- [Loan_A] est actif, emprunté par [Member_A] le 10 mars, dû le 24 mars, jamais prolongé

**WHEN:**
- [Principal_A] prolonge [Loan_A] le 20 mars

**THEN:**
- la demande est acceptée avec le statut 200
- le prêt retourné est dû le 7 avril et son nombre de prolongations est 1

**NOTES:** Le 3 avril au lieu du 7 avril signifie que le calcul part du jour de la demande, et non de la date de retour.

### TS-01.02: Deuxième prolongation, la dernière permise

**Traces to:** F-01.2 x SC-04
**Category:** BOUNDARY
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, dû le 7 avril, déjà prolongé 1 fois

**WHEN:**
- [Principal_A] prolonge [Loan_A] le 2 avril

**THEN:**
- le prêt est dû le 21 avril et son nombre de prolongations est 2
- relu ensuite, le prêt montre les mêmes valeurs

**NOTES:** La relecture part d'un prêt déjà prolongé : avec un compteur à 0, une perte du compteur passerait inaperçue.

### TS-01.03: Le soir même de la date de retour à Montréal

**Traces to:** F-01.3 x SC-02
**Category:** BOUNDARY
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, dû le 24 mars, jamais prolongé

**WHEN:**
- [Principal_A] prolonge [Loan_A] le 24 mars à 22 h, soit le 25 mars à 2 h en UTC

**THEN:**
- la prolongation est acceptée et le prêt est dû le 7 avril

**NOTES:** Un refus signifie que le jour courant est lu en UTC.

### TS-01.04: Deux demandes l'une après l'autre

**Traces to:** F-01.4
**Category:** EDGE CASE
**Criticality:** MEDIUM

**GIVEN:**
- [Loan_A] est actif, dû le 24 mars, jamais prolongé

**WHEN:**
- [Principal_A] prolonge [Loan_A] deux fois de suite le 20 mars

**THEN:**
- les deux demandes sont acceptées
- le prêt est dû le 21 avril et son nombre de prolongations est 2

### TS-01.05: Deux demandes au même instant, une seule prolongation restante

**Traces to:** F-01.5 x SC-06
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, à jour, dû le 7 avril, déjà prolongé 1 fois

**WHEN:**
- deux demandes de prolongation de [Loan_A] arrivent au même instant, le 2 avril
- la deuxième demande commence alors que la première a déjà lu [Loan_A] et n'a pas encore enregistré sa modification
- les deux demandes sont distinctes : elles portent le même identifiant de prêt, sans rien partager d'autre

**THEN:**
- une seule est acceptée, l'autre est refusée avec le statut 409 et le code `LOAN_RENEWAL_LIMIT_REACHED`
- relu ensuite, le prêt est dû le 21 avril et son nombre de prolongations est 2

**NOTES:** Le résultat doit être le même à chaque exécution, pas seulement la plupart du temps.

### TS-01.06: Deux demandes au même instant, deux prolongations restantes

**Traces to:** F-01.5 x SC-06
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, à jour, dû le 24 mars, jamais prolongé

**WHEN:**
- deux demandes de prolongation de [Loan_A] arrivent au même instant, le 20 mars
- la deuxième demande commence alors que la première a déjà lu [Loan_A] et n'a pas encore enregistré sa modification
- les deux demandes sont distinctes : elles portent le même identifiant de prêt, sans rien partager d'autre

**THEN:**
- les deux sont acceptées
- relu ensuite, le prêt est dû le 21 avril et son nombre de prolongations est 2

**NOTES:** Un nombre de prolongations de 1 signifie qu'une modification a été perdue.

### TS-01.07: Prolongation et retour au même instant

**Traces to:** F-01.6 x SC-06
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Loan_A] est actif, à jour, dû le 24 mars, jamais prolongé

**WHEN:**
- une prolongation et un retour de [Loan_A] arrivent au même instant, le 20 mars
- la deuxième demande commence alors que la première a déjà lu [Loan_A] et n'a pas encore enregistré sa modification
- les deux demandes sont distinctes : elles portent le même identifiant de prêt, sans rien partager d'autre

**THEN:**
- le retour est accepté
- la prolongation est soit acceptée, soit refusée avec le code `LOAN_ALREADY_RETURNED`
- relu ensuite, le prêt est retourné et porte son heure de retour, dans les deux cas
- si la prolongation a été acceptée, le prêt relu est dû le 7 avril et son nombre de prolongations est 1
- si elle a été refusée, le prêt relu est dû le 24 mars et son nombre de prolongations est 0

**NOTES:** Un prêt redevenu actif est le pire échec possible : l'article est rapporté mais compte encore comme emprunté.
Une prolongation acceptée puis effacée par le retour est aussi un échec. Vérifier les deux ordres : la prolongation qui
commence en premier, puis le retour qui commence en premier.

### TS-01.09: Le reste du prêt ne change pas

**Traces to:** F-01.1
**Category:** EDGE CASE
**Criticality:** MEDIUM

**GIVEN:**
- [Loan_A] est actif, à jour, avec un membre, un article et une heure d'emprunt connus

**WHEN:**
- [Principal_A] prolonge [Loan_A]

**THEN:**
- le prêt garde le même identifiant, le même membre, le même article et la même heure d'emprunt
- le prêt est toujours actif et n'a pas d'heure de retour

### TS-01.10: Un nombre de prolongations impossible

**Traces to:** SC-01
**Category:** CONSTRAINT VALIDATION
**Criticality:** MEDIUM

**GIVEN:**
- les données d'un prêt valide, sauf le nombre de prolongations

**WHEN:**
- on tente de former ce prêt avec un nombre de prolongations de -1, puis de 3

**THEN:**
- les deux tentatives échouent et aucun prêt n'existe avec ces valeurs
- avec 0 et avec 2, le prêt existe

## Coverage Summary

- **F-01.1** -> TS-01.01, TS-01.09 — Happy Path, Edge Case
- **F-01.2** -> TS-01.02 — Boundary, avec relecture
- **F-01.3** -> TS-01.03 — Boundary
- **F-01.4** -> TS-01.04 — Edge Case
- **F-01.5** -> TS-01.05, TS-01.06 — Edge Case
- **F-01.6** -> TS-01.07 — Edge Case
- **SC-01** -> TS-01.10 — Constraint Validation
- **SC-02** -> TS-01.03 — Boundary. Voir aussi TS-02.05.
- **SC-04** -> TS-01.02 — le prêt est relu après la prolongation
- **SC-05** -> TS-01.01 — le statut 200 se vérifie par la demande imposée par le ticket
- **SC-06** -> TS-01.05, TS-01.06, TS-01.07 — Edge Case. Voir aussi TS-03.05.

**Total spec scenarios in scope:** 6
**Total test scenarios generated:** 9
**Expansion ratio:** 1.5

### Gaps
- SC-03 est couvert par TS-02.10.
- TS-01.08 est retiré : il répétait TS-01.02. Son numéro n'est pas réutilisé.

### Glossary Gaps
- « Prolongation » et « nombre de prolongations » sont définis dans la spec, pas encore dans le glossaire.
