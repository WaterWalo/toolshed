# Spec: Nom et catégorie de l'article dans la liste des prêts

**Source:** backlog/TICKET-3.md
**Epic:** N/A — single spec
**Glossary:** specs/glossary.md
**Generated:** 2026-12-21
**Status:** APPROVED

## Objectif

Le service à la clientèle voit le nom et la catégorie de l'article de chaque prêt dans la liste des prêts d'un membre, sans chercher l'article à la main.

## System Constraints

- **SC-01**: Dans la liste, les sept champs actuels d'un prêt gardent leur nom et leur valeur. Deux champs s'ajoutent : `itemName` et `itemCategory`.
- **SC-02**: Les réponses du détail, de la création et du retour d'un prêt restent inchangées, avec sept champs. Elles ne contiennent ni `itemName` ni `itemCategory`.
- **SC-03**: Pour un même prêt, les sept champs communs ont les mêmes valeurs dans la liste et dans le détail. Cette contrainte remplace SC-02 dans specs/detail-pret.md, qui exigeait exactement le même format.
- **SC-04**: Un article introuvable ne fait jamais échouer la consultation d'une liste de prêts.
- **SC-05**: La permission et les erreurs actuelles de la liste restent inchangées.

## Feature Specs

### F-01: Voir l'article dans la liste des prêts | MUST

**F-01.1: Liste des prêts d'un membre**
- **GIVEN** un utilisateur autorisé à lire les prêts et un membre qui a plusieurs prêts d'articles différents
- **WHEN** il consulte la liste des prêts de ce membre
- **THEN** chaque prêt porte le nom de son propre article dans `itemName` et le code de sa catégorie dans `itemCategory`, comme `POWER_TOOL` [ASSUMPTION A-02], et l'ordre de la liste ne change pas

**F-01.2: Article supprimé ou introuvable**
- **GIVEN** un utilisateur autorisé à lire les prêts et un membre dont un des prêts porte sur un article supprimé logiquement ou introuvable
- **WHEN** il consulte la liste des prêts de ce membre
- **THEN** la réponse est 200, ce prêt garde son `itemId`, `itemName` et `itemCategory` sont présents avec la valeur nulle, et les autres prêts sont complets [ASSUMPTION A-01]

**F-01.3: Membre sans prêt**
- **GIVEN** un utilisateur autorisé à lire les prêts et un membre qui n'a aucun prêt
- **WHEN** il consulte la liste des prêts de ce membre
- **THEN** il reçoit une liste vide, comme aujourd'hui

## Hors portée

- Le nom et la catégorie dans le détail d'un prêt : exclus par décision de l'utilisateur, le 2026-12-21.
- Le nom et la catégorie en français et en anglais : TICKET-1, reporté.
- La distinction des prêts en retard : TICKET-4.
- Le nom d'un article au moment de l'emprunt.

## Open Questions

- OQ-01 (ne bloque pas) : si l'article d'un ancien prêt a été retiré du catalogue, est-ce acceptable de laisser son nom vide ? En attendant le PO, A-01 s'applique.

## Assumptions

- A-01 : oui, le prêt reste affiché avec un nom et une catégorie nuls. Aucune opération actuelle ne supprime un article.
- A-02 : la catégorie sort en code, comme `status`. Aucun libellé n'existe aujourd'hui.
- A-03 : le nom affiché est le nom actuel de l'article. S'il est renommé, ses anciens prêts montrent le nouveau nom.
