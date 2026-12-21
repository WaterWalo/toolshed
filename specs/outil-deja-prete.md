# Spec: Refuser de prêter un outil déjà prêté
**Source:** backlog/F03.md
**Epic:** N/A — single spec
**Glossary:** specs/glossary.md
**Generated:** 2026-12-20
**Status:** APPROVED — 2026-12-20

Un outil ne peut avoir qu'un seul prêt actif à la fois. Une demande d'emprunt pour un outil déjà prêté est refusée, même
si deux demandes arrivent au même instant.

## Nouveaux termes

À reporter dans `specs/glossary.md` après l'intégration du ticket.

**Déjà prêté (Already on Loan)**
Se dit d'un article qui a un prêt actif, en retard ou non. L'article redevient disponible dès que ce prêt est retourné.

**Utilisateur autorisé (Principal), limite à compléter**
*Cannot:* prêter un article déjà prêté, même au membre qui l'a en main.

## System Constraints

- **SC-01**: Un article a au plus un prêt actif, à tout moment, peu importe le nombre de demandes simultanées.
- **SC-02**: Une demande d'emprunt refusée ne change rien : aucun prêt n'est créé et le prêt actif de l'article reste
  identique.
- **SC-03**: Les emprunts et les retours demandés au même instant pour un même article donnent le même résultat que s'ils
  étaient traités l'un après l'autre.
- **SC-04**: Chaque demande simultanée reçoit une réponse, acceptée ou refusée. Aucune ne reste bloquée.
- **SC-05**: La protection de l'emprunt cohabite avec celle du ticket F01, qui protège la prolongation et le retour d'un
  même prêt. Une fois les deux tickets intégrés, les garanties des deux specs restent vraies ensemble.

## Features

### F-01: Refuser un outil déjà prêté | MUST

Les vérifications d'une demande d'emprunt se font dans cet ordre. La première qui échoue donne la réponse, les suivantes
ne sont pas faites. Les quatre premières existent déjà et ne changent pas :

1. permission d'écriture des prêts
2. membre inconnu
3. article inconnu
4. le membre a un prêt en retard
5. l'article est déjà prêté (nouveau)

**F-01.1: L'outil est chez un autre membre**
- **GIVEN** Ana a un prêt actif et à jour pour la perceuse
- **AND** Bob n'a aucun prêt en retard
- **WHEN** l'utilisateur autorisé demande de prêter la perceuse à Bob
- **THEN** la demande est refusée avec le statut 409 et le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- **AND** le message dit seulement que l'article est déjà prêté : ni date de retour, ni membre qui l'a emprunté
- **AND** aucun prêt n'est créé pour Bob, et le prêt d'Ana ne change pas

**F-01.2: L'outil est en retard chez un autre membre**
- **GIVEN** Ana a un prêt actif pour la perceuse, dont la date de retour est passée
- **AND** Bob n'a aucun prêt en retard
- **WHEN** l'utilisateur autorisé demande de prêter la perceuse à Bob
- **THEN** la demande est refusée avec le même statut, le même code et le même message que F-01.1

**F-01.3: Le même membre redemande l'outil qu'il a déjà**
- **GIVEN** Ana a un prêt actif et à jour pour la perceuse
- **WHEN** l'utilisateur autorisé demande encore de prêter la perceuse à Ana, par exemple après un double clic
- **THEN** la demande est refusée comme en F-01.1
- **AND** Ana n'a toujours qu'un seul prêt pour la perceuse, avec la même date de retour

**F-01.4: L'outil a été retourné**
- **GIVEN** tous les prêts passés de la perceuse sont retournés, à temps ou en retard
- **AND** Bob n'a aucun prêt en retard
- **WHEN** l'utilisateur autorisé demande de prêter la perceuse à Bob
- **THEN** la demande est acceptée et un nouveau prêt actif est créé, dû 14 jours après le jour de l'emprunt
- **AND** les prêts passés de la perceuse ne changent pas

**F-01.5: Un autre outil est prêté**
- **GIVEN** Ana a un prêt actif et à jour pour la perceuse
- **AND** la scie n'a aucun prêt actif
- **WHEN** l'utilisateur autorisé demande de prêter la scie à Ana
- **THEN** la demande est acceptée : seul l'outil demandé compte

**F-01.6: Le membre est en retard et l'outil est déjà prêté**
- **GIVEN** Bob a un prêt en retard, et la perceuse est chez Ana
- **WHEN** l'utilisateur autorisé demande de prêter la perceuse à Bob
- **THEN** la demande est refusée avec le statut 409 et le code `MEMBER_HAS_OVERDUE_LOAN`
- **AND** la réponse ne dit pas que la perceuse est déjà prêtée

### F-02: Une seule demande acceptée au même instant | MUST

**Requires:** F-01 (Refuser un outil déjà prêté)

« Au même instant » : la deuxième demande commence avant que la première ait fini d'enregistrer son prêt.

**F-02.1: Deux membres demandent le même outil**
- **GIVEN** la perceuse n'a aucun prêt actif, et ni Bob ni Chloé n'ont de prêt en retard
- **WHEN** les demandes de Bob et de Chloé pour la perceuse arrivent au même instant
- **THEN** une seule est acceptée, peu importe laquelle
- **AND** l'autre est refusée avec le statut 409 et le code `LOANABLE_ITEM_ALREADY_ON_LOAN`
- **AND** la perceuse a exactement un prêt actif, celui de la demande acceptée

**F-02.2: Deux outils différents**
- **GIVEN** la perceuse et la scie n'ont aucun prêt actif
- **WHEN** une demande pour la perceuse et une demande pour la scie arrivent au même instant
- **THEN** les deux sont acceptées

**F-02.3: Un emprunt et un retour du même outil**
- **GIVEN** la perceuse est chez Ana, et Bob n'a aucun prêt en retard
- **WHEN** le retour d'Ana et la demande de Bob arrivent au même instant
- **THEN** le retour d'Ana est accepté dans tous les cas
- **AND** la demande de Bob est soit acceptée, si elle passe après le retour, soit refusée avec le code
  `LOANABLE_ITEM_ALREADY_ON_LOAN`
- **AND** la perceuse n'a jamais deux prêts actifs

## Out of Scope

- Montrer la date de retour prévue dans le refus : écarté par le PO, pourra être ajouté plus tard. | WON'T
- Montrer plusieurs raisons de refus dans une même réponse. | WON'T
- Consulter la disponibilité d'un outil avant de le demander. | WON'T
- Réserver un outil ou attendre son retour. | WON'T
- **F01**, prolonger un prêt, et protéger deux opérations simultanées sur un même prêt : ticket séparé. | WON'T
- Reprise de données : les données sont en mémoire, aucun double prêt existant n'est à corriger. | WON'T

## Decisions

- D-01: Le refus dit seulement « déjà prêté » (réponse du PO à la question 1).
- D-02: Le retard du membre passe avant l'outil déjà prêté (réponse du PO à la question 2).
- D-03: Un prêt en retard est encore actif, donc son outil n'est pas disponible (ticket, résultat attendu 3).
- D-04: La règle vise tout prêt actif, y compris celui du membre qui fait la demande (ticket, résultat attendu 1).
- D-05: Le refus porte le statut 409, comme les refus semblables, et le nouveau code `LOANABLE_ITEM_ALREADY_ON_LOAN`, sur
  le modèle de `LOANABLE_ITEM_NOT_FOUND` (confirmé à l'approbation de la spec).

## Open Questions

Aucune.

## Assumptions

Aucune.
