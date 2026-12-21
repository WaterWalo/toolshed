# Spec: Prolonger un prêt
**Source:** backlog/F01.md
**Epic:** N/A — single spec
**Glossary:** specs/glossary.md
**Generated:** 2026-12-20
**Status:** APPROVED — 2026-12-20

L'utilisateur autorisé peut repousser la date de retour d'un prêt actif de 14 jours, au plus 2 fois, sans que le membre
rapporte l'article.

## Nouveaux termes

À reporter dans `specs/glossary.md` après l'intégration du ticket.

**Prolongation (Renewal)**
Report de la date de retour d'un prêt actif, de 14 jours à partir de sa date de retour actuelle. Le prêt reste le même :
même membre, même article, même heure d'emprunt.

**Nombre de prolongations (Renewal Count)**
Nombre de fois où un prêt a été prolongé : 0, 1 ou 2.

**Date de retour (Due Date), définition à compléter**
14 jours après le jour de l'emprunt, plus 14 jours par prolongation.

**Utilisateur autorisé (Principal), limite à compléter**
*Cannot:* prolonger un prêt sans la permission d'écriture des prêts.

## System Constraints

- **SC-01**: Le nombre de prolongations d'un prêt est toujours 0, 1 ou 2. Un prêt avec une autre valeur ne peut pas
  exister, peu importe comment il est créé ou relu.
- **SC-02**: « Aujourd'hui » est le jour courant au fuseau de Montréal, selon l'horloge de l'application.
- **SC-03**: Une prolongation refusée ne modifie aucun prêt : ni la date de retour, ni le nombre de prolongations.
- **SC-04**: Le nombre de prolongations est conservé avec le prêt : il est le même quand le prêt est relu plus tard.
- **SC-05**: La prolongation est demandée par `POST /loans/{loanId}/renew`, imposé par le ticket.
- **SC-06**: Les prolongations et les retours demandés au même instant sur un même prêt donnent le même résultat que s'ils
  étaient traités l'un après l'autre. Aucune modification n'est perdue.

## Features

### F-01: Prolonger un prêt | MUST

**Requires:** F-02 (Refuser une prolongation)

**F-01.1: Première prolongation (happy path)**
- **GIVEN** un prêt actif, emprunté le 10 mars, dû le 24 mars, jamais prolongé
- **AND** le membre n'a aucun prêt en retard
- **WHEN** l'utilisateur autorisé prolonge le prêt le 20 mars
- **THEN** le prêt est dû le 7 avril, soit 14 jours après l'ancienne date de retour, et non après le jour de la demande
- **AND** le nombre de prolongations est 1
- **AND** le prêt à jour est retourné avec le statut 200
- **AND** le prêt reste actif, avec le même membre, le même article et la même heure d'emprunt

**F-01.2: Deuxième prolongation, la dernière permise**
- **GIVEN** un prêt actif, dû le 7 avril, déjà prolongé 1 fois
- **WHEN** l'utilisateur autorisé le prolonge le 2 avril
- **THEN** le prêt est dû le 21 avril et le nombre de prolongations est 2

**F-01.3: Prolongation le jour même de la date de retour (bord)**
- **GIVEN** un prêt actif, dû le 24 mars
- **WHEN** l'utilisateur autorisé le prolonge le 24 mars à 22 h, heure de Montréal, alors qu'on est déjà le 25 mars en UTC
- **THEN** la prolongation est acceptée et le prêt est dû le 7 avril

**F-01.4: Deux demandes de suite sur le même prêt (bord)**
- **GIVEN** un prêt actif, jamais prolongé, dû le 24 mars
- **WHEN** l'utilisateur autorisé envoie deux demandes de prolongation l'une après l'autre
- **THEN** chaque demande compte pour une prolongation : le prêt est dû le 21 avril et le nombre de prolongations est 2

**F-01.5: Deux prolongations au même instant (concurrence)**
- **GIVEN** un prêt actif, à jour, déjà prolongé 1 fois
- **WHEN** deux demandes de prolongation arrivent au même instant
- **THEN** une seule est acceptée et le nombre de prolongations est 2
- **AND** l'autre est refusée avec le statut 409 et le code `LOAN_RENEWAL_LIMIT_REACHED`
- **AND** si le prêt n'avait jamais été prolongé, les deux sont acceptées et la date de retour est repoussée de 28 jours

**F-01.6: Prolongation et retour au même instant (concurrence)**
- **GIVEN** un prêt actif, à jour, jamais prolongé
- **WHEN** une prolongation et un retour arrivent au même instant
- **THEN** le prêt est retourné à la fin, dans tous les cas : il ne redevient jamais actif
- **AND** la prolongation est soit acceptée avant le retour, soit refusée avec le code `LOAN_ALREADY_RETURNED`

### F-02: Refuser une prolongation | MUST

Les vérifications se font dans cet ordre. La première qui échoue donne la réponse, les suivantes ne sont pas faites :

1. permission d'écriture des prêts
2. prêt inconnu
3. prêt déjà retourné
4. ce prêt est en retard
5. un autre prêt du membre est en retard
6. limite de 2 prolongations atteinte

**F-02.1: Permission manquante**
- **GIVEN** un appelant sans la permission d'écriture des prêts
- **WHEN** il demande la prolongation d'un prêt, existant ou non
- **THEN** la demande est refusée avec le statut 403 et le code `UNAUTHORIZED`
- **AND** la réponse ne révèle pas si le prêt existe

**F-02.2: Prêt inconnu**
- **GIVEN** un identifiant qui ne correspond à aucun prêt, ou à un prêt supprimé
- **WHEN** l'utilisateur autorisé demande sa prolongation
- **THEN** la demande est refusée avec le statut 404 et le code `LOAN_NOT_FOUND`

**F-02.3: Prêt déjà retourné**
- **GIVEN** un prêt retourné
- **WHEN** l'utilisateur autorisé demande sa prolongation
- **THEN** la demande est refusée avec le statut 409 et le code `LOAN_ALREADY_RETURNED`

**F-02.4: Prêt en retard**
- **GIVEN** un prêt actif, dû le 24 mars
- **WHEN** l'utilisateur autorisé demande sa prolongation le 25 mars
- **THEN** la demande est refusée avec le statut 409 et le code `LOAN_OVERDUE`

**F-02.5: Un autre prêt du membre est en retard**
- **GIVEN** un membre qui a deux prêts en même temps, sur deux articles : l'un à jour, l'autre en retard
- **WHEN** l'utilisateur autorisé demande la prolongation du prêt à jour
- **THEN** la demande est refusée avec le statut 409 et le code `MEMBER_HAS_OVERDUE_LOAN`
- **AND** le message convient autant à une prolongation qu'à un emprunt

**F-02.6: Les prêts qui ne bloquent pas**
- **GIVEN** un membre qui a un prêt à jour, un prêt retourné après sa date de retour, et aucun prêt en retard
- **AND** un autre membre qui a un prêt en retard
- **WHEN** l'utilisateur autorisé demande la prolongation du prêt à jour
- **THEN** la prolongation est acceptée

**F-02.7: Limite atteinte**
- **GIVEN** un prêt actif, à jour, déjà prolongé 2 fois
- **AND** le membre n'a aucun prêt en retard
- **WHEN** l'utilisateur autorisé demande une 3e prolongation
- **THEN** la demande est refusée avec le statut 409 et le code `LOAN_RENEWAL_LIMIT_REACHED`

**F-02.8: Plusieurs refus s'appliquent**
- **GIVEN** un prêt déjà prolongé 2 fois
- **WHEN** l'utilisateur autorisé demande sa prolongation dans un des cas suivants
- **THEN** la réponse suit l'ordre des vérifications :
  - le prêt est retourné : `LOAN_ALREADY_RETURNED`
  - le prêt est en retard : `LOAN_OVERDUE`
  - le prêt est à jour et un autre prêt du membre est en retard : `MEMBER_HAS_OVERDUE_LOAN`
- **AND** si ce prêt et un autre prêt du membre sont tous les deux en retard, la réponse est `LOAN_OVERDUE`

### F-03: Montrer le nombre de prolongations | MUST

**F-03.1: Nouveau prêt**
- **GIVEN** un membre et un article qui permettent un emprunt
- **WHEN** l'utilisateur autorisé crée le prêt
- **THEN** la réponse montre `renewalCount` égal à 0

**F-03.2: Partout où un prêt est retourné**
- **GIVEN** un prêt prolongé 1 fois
- **WHEN** l'utilisateur autorisé liste les prêts du membre, ou enregistre le retour de ce prêt
- **THEN** la réponse montre `renewalCount` égal à 1 et la date de retour prolongée

## Out of Scope

- **F01-b**, file d'attente : refuser une prolongation parce qu'un autre membre attend l'article. | WON'T
- L'historique des prolongations : seul le compteur est gardé. | WON'T
- **F02**, annuler une prolongation : reporté dans son propre ticket, `backlog/F02.md`. | WON'T
- **F03**, empêcher de prêter un outil déjà prêté, même au même instant : ticket séparé, `backlog/F03.md`. | WON'T
- Reprise de données : les données sont en mémoire, aucun prêt existant n'est à convertir. | WON'T

## Decisions

- D-01: Un membre qui a un prêt en retard ne peut pas prolonger ses autres prêts (réponse du PO à Q1).
- D-02: Tout retard passe avant la limite de prolongations (complément à Q2).
- D-03: Chaque demande acceptée compte, même envoyée deux fois par erreur, comme un double clic. Voir F-01.4.
- D-04: Le refus « un autre prêt en retard » réutilise le code `MEMBER_HAS_OVERDUE_LOAN`, déjà renvoyé à l'emprunt. Son
  message est élargi à la prolongation, donc il change aussi pour un emprunt refusé.
- D-05: La concurrence est gérée pour la prolongation et le retour d'un même prêt. L'opération de retour existante est donc
  touchée, sans changer son comportement habituel. Voir SC-06.

## Open Questions

Aucune.

## Assumptions

Aucune.
