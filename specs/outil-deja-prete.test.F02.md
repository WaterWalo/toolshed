# Test Scenarios: F-02 — Une seule demande acceptée au même instant

**Source spec:** specs/outil-deja-prete.md
**Scope:** F-02
**Generated:** 2026-12-20
**Status:** APPROVED — 2026-12-20

## Prerequisites

- [Principal_A] est un utilisateur autorisé qui a la permission d'écriture des prêts.
- [Member_A], [Member_B] et [Member_C] sont des membres distincts, sans aucun prêt en retard.
- [Item_A] et [Item_B] sont deux articles empruntables distincts.
- Toutes les demandes sont faites le 10 mars 2026, au fuseau de Montréal.
- « Au même instant » veut dire que les deux demandes se croisent à coup sûr, à chaque exécution : la deuxième commence
  alors que la première a déjà lu les prêts, et n'a encore rien enregistré ni répondu. Les lancer ensemble ne suffit pas :
  elles se croisent rarement, et le test réussirait même sans protection.
- Une demande qui attend la fin de l'autre est un comportement correct. Une demande qui n'a toujours pas de réponse
  après 5 secondes est un échec.

### TS-02.01: Deux membres demandent le même article

**Traces to:** F-02.1 x SC-01
**Category:** EDGE CASE
**Criticality:** BLOCKING

**GIVEN:**
- [Item_A] n'a aucun prêt actif

**WHEN:**
- les demandes de [Member_B] et de [Member_C] pour [Item_A] arrivent au même instant

**THEN:**
- une seule est acceptée, peu importe laquelle
- l'autre est refusée avec le statut 409 et le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- relus ensuite, les prêts des deux membres comptent en tout un seul prêt actif pour [Item_A], celui de la demande
  acceptée

**NOTES:** Le résultat doit être le même à chaque exécution. Le test doit échouer si la vérification et
l'enregistrement redeviennent deux étapes séparées.

### TS-02.03: Beaucoup de demandes pour le même article

**Traces to:** SC-01 x SC-04
**Category:** CONSTRAINT VALIDATION
**Criticality:** HIGH

**GIVEN:**
- [Item_A] n'a aucun prêt actif
- 20 membres distincts n'ont aucun prêt en retard

**WHEN:**
- les 20 demandes pour [Item_A], une par membre, sont lancées ensemble

**THEN:**
- les 20 demandes reçoivent une réponse
- une seule est acceptée, les 19 autres sont refusées avec le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- [Item_A] a un seul prêt actif

**NOTES:** Complète TS-02.01 sans le remplacer : ici, le croisement des demandes dépend du hasard.

### TS-02.04: Deux articles différents

**Traces to:** F-02.2
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Item_A] et [Item_B] n'ont aucun prêt actif

**WHEN:**
- la demande de [Member_B] pour [Item_A] et celle de [Member_C] pour [Item_B] arrivent au même instant

**THEN:**
- les deux sont acceptées
- relus ensuite, les deux prêts existent et sont actifs

### TS-02.05: Un emprunt et un retour du même article

**Traces to:** F-02.3 x SC-03
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a un prêt actif et à jour pour [Item_A]

**WHEN:**
- le retour de ce prêt et la demande de [Member_B] pour [Item_A] arrivent au même instant, dans un des cas suivants :
  - cas A : le retour commence en premier
  - cas B : la demande d'emprunt commence en premier, et a déjà vu que l'article est chez [Member_A]

**THEN:**
- le retour est accepté et, relu ensuite, le prêt de [Member_A] est retourné et porte son heure de retour
- la demande de [Member_B] est soit acceptée, soit refusée avec le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- si elle est acceptée, le prêt de [Member_B] est le seul prêt actif de [Item_A]
- si elle est refusée, [Item_A] n'a aucun prêt actif et [Member_B] n'a aucun prêt

**NOTES:** Chaque cas est un test distinct. Un prêt de [Member_A] redevenu actif est le pire échec possible.

### TS-02.06: Un refus ne bloque pas les demandes suivantes

**Traces to:** SC-04
**Category:** CONSTRAINT VALIDATION
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a un prêt actif et à jour pour [Item_A]
- une demande de [Member_B] pour [Item_A] vient d'être refusée

**WHEN:**
- [Principal_A] enregistre le retour du prêt de [Member_A], puis demande de prêter [Item_A] à [Member_B]
- le refus, le retour et la nouvelle demande sont traités indépendamment, comme trois appels venus de trois comptoirs

**THEN:**
- le retour, puis l'emprunt, sont acceptés
- [Member_B] a un seul prêt pour [Item_A], et il est actif

**NOTES:** Une demande sans réponse signifie que le refus a laissé l'article bloqué. Traitées par le même fil
d'exécution, les trois demandes réussiraient même avec un blocage oublié : il faut un fil distinct pour chacune.

## Coverage Summary

- **F-02.1** -> TS-02.01, TS-02.03 — Edge Case, Constraint Validation
- **F-02.2** -> TS-02.04 — Edge Case
- **F-02.3** -> TS-02.05 — Edge Case
- **SC-01** -> TS-02.01, TS-02.03 — Constraint Validation
- **SC-03** -> TS-02.05 — Edge Case
- **SC-04** -> TS-02.03, TS-02.06 — Constraint Validation

**Total spec scenarios in scope:** 3
**Total test scenarios generated:** 5
**Expansion ratio:** 1.7

### Gaps
- TS-02.02, le double clic simultané, est retiré : TS-02.01 et TS-01.05 le couvrent. Son numéro n'est pas réutilisé.
- SC-05, la cohabitation avec F01, ne peut pas être vérifiée ici : la prolongation n'existe pas dans cette branche. Au
  moment d'intégrer le second ticket, tous les scénarios simultanés des deux specs doivent réussir ensemble.

### Glossary Gaps
- Aucun de plus que ceux de F-01.
