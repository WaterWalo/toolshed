# Spec: Détail d'un prêt

**Source:** backlog/TICKET-2.md
**Epic:** N/A — single spec
**Glossary:** specs/glossary.md
**Generated:** 2026-12-21
**Status:** APPROVED

## Objectif

Le service à la clientèle consulte un seul prêt à partir de son identifiant, par `GET /loans/{id}`, sans sortir tout l'historique du membre.

## System Constraints

- **SC-01**: La consultation est une lecture seule. Elle ne modifie ni le prêt, ni le membre, ni l'article.
- **SC-02**: Le prêt a exactement le même format que dans la liste des prêts d'un membre : `id`, `memberId`, `itemId`, `borrowedAt`, `dueDate`, `returnedAt`, `status`. Pour un même prêt, les deux réponses portent les mêmes valeurs.
- **SC-03**: Les erreurs suivent le format standard déjà produit par l'application : `status`, `title`, `detail`, `instance`, `code`.
- **SC-04**: La permission de lecture des prêts est vérifiée avant toute recherche. Un refus ne révèle pas si le prêt existe.
- **SC-05**: Les réponses de la liste, de la création et du retour d'un prêt restent inchangées.

## Feature Specs

### F-01: Consulter un prêt par son identifiant | MUST

**F-01.1: Prêt actif**
- **GIVEN** un utilisateur autorisé à lire les prêts et un prêt actif
- **WHEN** il consulte ce prêt par son identifiant
- **THEN** il reçoit une réponse 200 avec les sept champs de ce prêt, `status` à `ACTIVE` et `returnedAt` présent avec la valeur nulle

**F-01.2: Prêt retourné**
- **GIVEN** un utilisateur autorisé à lire les prêts et un prêt retourné
- **WHEN** il consulte ce prêt par son identifiant
- **THEN** il reçoit une réponse 200 avec `status` à `RETURNED` et l'heure du retour dans `returnedAt`

**F-01.3: Prêt en retard**
- **GIVEN** un utilisateur autorisé à lire les prêts et un prêt actif dont la date de retour est passée
- **WHEN** il consulte ce prêt par son identifiant
- **THEN** il reçoit une réponse 200 avec `status` à `ACTIVE`, comme dans la liste [ASSUMPTION A-01]

**F-01.4: Identifiant inconnu**
- **GIVEN** un utilisateur autorisé à lire les prêts et un identifiant qui ne correspond à aucun prêt
- **WHEN** il consulte cet identifiant
- **THEN** il reçoit une erreur 404 avec `title` à `Not Found`, `detail` à `No loan found for id <id demandé>.`, `instance` égal au chemin demandé (`/loans/<id demandé>`) et `code` à `LOAN_NOT_FOUND`

**F-01.5: Identifiant mal formé**
- **GIVEN** un utilisateur autorisé à lire les prêts et un identifiant qui n'a pas la forme d'un identifiant de prêt, comme `abc`
- **WHEN** il consulte cet identifiant
- **THEN** il reçoit la même erreur 404 que pour un identifiant inconnu [ASSUMPTION A-02]

**F-01.6: Prêt supprimé logiquement**
- **GIVEN** un utilisateur autorisé à lire les prêts et un prêt supprimé logiquement
- **WHEN** il consulte ce prêt par son identifiant
- **THEN** il reçoit la même erreur 404 que pour un identifiant inconnu

**F-01.7: Permission de lecture absente**
- **GIVEN** un utilisateur sans la permission de lecture des prêts
- **WHEN** il consulte un identifiant, que le prêt existe ou non
- **THEN** il reçoit une erreur 403 avec `code` à `UNAUTHORIZED`, et aucune recherche de prêt n'est faite

**F-01.8: Membre ou article supprimé**
- **GIVEN** un utilisateur autorisé à lire les prêts et un prêt existant dont le membre ou l'article a été supprimé logiquement
- **WHEN** il consulte ce prêt par son identifiant
- **THEN** il reçoit une réponse 200 avec les sept champs du prêt, y compris les identifiants du membre et de l'article [ASSUMPTION A-03]

**F-01.9: Jamais le prêt de quelqu'un d'autre**
- **GIVEN** un utilisateur autorisé à lire les prêts, et plusieurs prêts de membres différents, dont deux portent sur le même article
- **WHEN** il consulte l'un de ces prêts par son identifiant
- **THEN** il reçoit ce prêt seulement, avec l'identifiant demandé et le membre à qui ce prêt appartient, et aucune donnée des autres prêts

**F-01.10: Identifiant d'un membre ou d'un article**
- **GIVEN** un utilisateur autorisé à lire les prêts et un membre qui a un prêt
- **WHEN** il consulte `/loans/{id}` avec l'identifiant de ce membre, ou celui de l'article, au lieu de celui du prêt
- **THEN** il reçoit la même erreur 404 que pour un identifiant inconnu, et aucun prêt

## Hors portée

- Limiter un membre à ses propres prêts [ASSUMPTION A-04].
- Le nom et la catégorie de l'article : TICKET-3.
- La distinction des prêts en retard : TICKET-4.
- Toute recherche de prêt autrement que par son identifiant.

## Open Questions

- Aucune question ne bloque ce ticket.
- OQ-01 (à régler avec TICKET-3) : quand la liste affichera le nom et la catégorie de l'article, le détail doit-il les afficher aussi ?

## Assumptions

- A-01 : un prêt en retard garde le statut `ACTIVE` jusqu'à TICKET-4, puisque seuls `ACTIVE` et `RETURNED` existent.
- A-02 : un identifiant mal formé est traité comme un identifiant inconnu, comme partout ailleurs dans l'application.
- A-04 : l'appelant est le service à la clientèle, qui peut consulter le prêt de n'importe quel membre, comme avec la liste. L'application connaît les permissions de l'appelant, pas son identité de membre : elle ne peut donc pas comparer l'appelant au membre du prêt.
- A-03 : le détail ne dépend que du prêt. La liste, elle, répond 404 si le membre est supprimé, car elle part du membre. Aucune opération actuelle ne supprime un membre ou un article.
