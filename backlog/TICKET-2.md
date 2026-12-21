## TICKET-2 — Endpoint pour le détail d'un prêt (loan)
 
Le service à la clientèle a besoin de consulter un seul prêt sans sortir tout l'historique d'un membre. Ajouter `GET /loans/{id}`, qui retourne le prêt dans le même format que l'endpoint de liste:
 
```json
{
  "id": "8f1c...",
  "memberId": "3a0b...",
  "itemId": "c47d...",
  "borrowedAt": "2026-08-01T14:32:00Z",
  "dueDate": "2026-08-15",
  "returnedAt": null,
  "status": "ACTIVE"
}
```
 
Un id inconnu retourne `404` avec le format d'erreur standard que le handler existant produit déjà:
 
```json
{
  "status": 404,
  "title": "Not Found",
  "detail": "No loan found for id 8f1c....",
  "instance": "/loans/8f1c...",
  "code": "LOAN_NOT_FOUND"
}
```
