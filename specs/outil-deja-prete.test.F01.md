# Test Scenarios: F-01 — Refuser un outil déjà prêté

**Source spec:** specs/outil-deja-prete.md
**Scope:** F-01
**Generated:** 2026-12-20
**Status:** APPROVED — 2026-12-20

## Prerequisites

- [Principal_A] est un utilisateur autorisé qui a la permission d'écriture des prêts, sauf indication contraire.
- [Member_A] et [Member_B] sont deux membres distincts. Sauf indication contraire, aucun des deux n'a de prêt en retard.
- [Item_A] et [Item_B] sont deux articles empruntables distincts.
- Toutes les dates sont en 2026, au fuseau de Montréal. Les demandes sont faites le 10 mars, sauf indication contraire.

### TS-01.01: Un article jamais prêté

**Traces to:** F-01.4
**Category:** HAPPY PATH
**Criticality:** BLOCKING

**GIVEN:**
- [Item_A] n'a jamais eu de prêt

**WHEN:**
- [Principal_A] demande de prêter [Item_A] à [Member_B]

**THEN:**
- la demande est acceptée et le prêt est actif, dû le 24 mars
- la liste des prêts de [Member_B] montre ce prêt

### TS-01.02: L'article est chez un autre membre

**Traces to:** F-01.1 x SC-02
**Category:** FAILURE
**Criticality:** BLOCKING

**GIVEN:**
- [Member_A] a un prêt actif pour [Item_A], emprunté le 5 mars et dû le 19 mars

**WHEN:**
- [Principal_A] demande de prêter [Item_A] à [Member_B]

**THEN:**
- la demande est refusée avec le statut 409 et le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- [Member_B] n'a aucun prêt
- relu ensuite, le prêt de [Member_A] est identique : actif, emprunté le 5 mars, dû le 19 mars

**NOTES:** Le statut 409 se vérifie dans la réponse reçue par l'appelant. Un refus correct mais mal traduit donnerait 500.

### TS-01.03: Le message ne dit rien de plus que « déjà prêté »

**Traces to:** F-01.1
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a un prêt actif pour [Item_A], dû le 19 mars

**WHEN:**
- [Principal_A] demande de prêter [Item_A] à [Member_B]

**THEN:**
- le message dit que l'article est déjà prêté
- la réponse ne contient ni la date de retour, ni le nom ou l'identifiant de [Member_A], ni l'identifiant de son
  prêt

**NOTES:** Réponse du PO à la question 1. Vérifier toute la réponse, pas seulement le message.

### TS-01.04: L'article est en retard chez un autre membre

**Traces to:** F-01.2
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a un prêt actif pour [Item_A], dû le 9 mars, donc en retard le 10 mars

**WHEN:**
- [Principal_A] demande de prêter [Item_A] à [Member_B] le 10 mars

**THEN:**
- la demande est refusée avec le statut 409 et le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- le message est identique à celui de TS-01.02 et ne dit pas que le prêt est en retard
- [Member_B] n'a aucun prêt

**NOTES:** Une date de retour passée ne libère pas l'article. Seul un retour le fait.

### TS-01.05: Le même membre redemande l'article qu'il a déjà

**Traces to:** F-01.3 x SC-02
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a un prêt actif et à jour pour [Item_A], dû le 19 mars

**WHEN:**
- [Principal_A] demande encore de prêter [Item_A] à [Member_A]

**THEN:**
- la demande est refusée avec le statut 409 et le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- [Member_A] a toujours un seul prêt pour [Item_A], dû le 19 mars

### TS-01.06: L'article a été retourné

**Traces to:** F-01.4
**Category:** HAPPY PATH
**Criticality:** BLOCKING

**GIVEN:**
- [Item_A] a deux prêts passés, tous deux retournés : l'un à temps, l'autre après sa date de retour
- le dernier retour a été enregistré par [Principal_A] juste avant la demande, le 10 mars

**WHEN:**
- [Principal_A] demande de prêter [Item_A] à [Member_B] le 10 mars

**THEN:**
- la demande est acceptée et le nouveau prêt est actif, dû le 24 mars
- relus ensuite, les deux prêts passés sont toujours retournés, avec la même heure de retour

### TS-01.07: Un prêt passé ne cache pas le prêt actif

**Traces to:** F-01.1 x F-01.4
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Item_A] a deux prêts retournés, puis un prêt actif et à jour chez [Member_A], le plus récent

**WHEN:**
- [Principal_A] demande de prêter [Item_A] à [Member_B]

**THEN:**
- la demande est refusée avec le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- [Member_B] n'a aucun prêt

**NOTES:** Une acceptation signifie que le premier prêt trouvé, déjà retourné, a suffi pour croire l'article libre.

### TS-01.08: Un autre article est prêté

**Traces to:** F-01.5
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Member_A] a un prêt actif et à jour pour [Item_A]
- [Item_B] n'a aucun prêt actif

**WHEN:**
- [Principal_A] demande de prêter [Item_B] à [Member_A]

**THEN:**
- la demande est acceptée
- [Member_A] a deux prêts actifs, un par article

### TS-01.09: Le retard du membre passe avant l'article déjà prêté

**Traces to:** F-01.6
**Category:** EDGE CASE
**Criticality:** HIGH

**GIVEN:**
- [Item_A] est déjà prêté et le membre qui le demande a un prêt en retard, dans un des cas suivants :
  - cas A : [Member_B] demande [Item_A], qui est chez [Member_A], et a un prêt en retard pour [Item_B]
  - cas B : [Member_A] redemande [Item_A], alors que son propre prêt pour [Item_A] est en retard

**WHEN:**
- [Principal_A] demande de prêter [Item_A] à ce membre

**THEN:**
- dans les deux cas, la demande est refusée avec le statut 409 et le code `MEMBER_HAS_OVERDUE_LOAN`
- la réponse ne dit pas que [Item_A] est déjà prêté
- aucun prêt n'est créé

**NOTES:** Réponse du PO à la question 2. Chaque cas est un test distinct.

### TS-01.10: Les refus existants passent avant l'article déjà prêté

**Traces to:** F-01, ordre des vérifications
**Category:** FAILURE
**Criticality:** HIGH

**GIVEN:**
- [Item_A] est déjà prêté à [Member_A], et la demande est dans un des cas suivants :
  - cas A : [Principal_B], qui n'a que la permission de lecture des prêts, demande [Item_A] pour [Member_B]
  - cas B : [Principal_A] demande [Item_A] pour [Member_Unknown], qui ne correspond à aucun membre
  - cas C : [Principal_A] demande [Item_Unknown], qui ne correspond à aucun article, pour [Member_B], qui a un prêt en
    retard

**WHEN:**
- la demande est envoyée

**THEN:**
- cas A : la demande est refusée avec le statut 403 et le code `UNAUTHORIZED`
- cas B : la demande est refusée avec le statut 404 et le code `MEMBER_NOT_FOUND`
- cas C : la demande est refusée avec le statut 404 et le code `LOANABLE_ITEM_NOT_FOUND`
- dans les trois cas, aucun prêt n'est créé

**NOTES:** Chaque cas est un test distinct. Dans le cas A, un 409 révélerait à un appelant non autorisé que l'article est prêté.

## Coverage Summary

- **F-01.1** -> TS-01.02, TS-01.03, TS-01.07 — Failure, Edge Case
- **F-01.2** -> TS-01.04 — Edge Case
- **F-01.3** -> TS-01.05 — Edge Case
- **F-01.4** -> TS-01.01, TS-01.06, TS-01.07 — Happy Path, Edge Case
- **F-01.5** -> TS-01.08 — Edge Case
- **F-01.6** -> TS-01.09 — Edge Case
- **Ordre des vérifications** -> TS-01.09, TS-01.10 — Edge Case, Failure
- **SC-01** -> TS-01.02, TS-01.05. Voir surtout TS-02.01 à TS-02.05.
- **SC-02** -> TS-01.02, TS-01.05 — les prêts sont relus après le refus

**Total spec scenarios in scope:** 6
**Total test scenarios generated:** 10
**Expansion ratio:** 1.7

### Gaps
- Un article inconnu ne peut pas être déjà prêté : l'ordre entre ces deux refus n'est pas observable. TS-01.10 vérifie
  que l'article inconnu passe avant le retard du membre.

### Glossary Gaps
- « Déjà prêté » est défini dans la spec, pas encore dans le glossaire.
