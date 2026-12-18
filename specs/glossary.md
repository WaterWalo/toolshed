# Domain Glossary

Tiré du README et du code. Les points marqués `[ASSUMPTION]` restent à confirmer avec le PO.

## Actors

**Membre (Member)**
Personne inscrite à la bibliothèque, avec un nom complet et un courriel.
*Cannot:* emprunter un article tant qu'un de ses prêts est en retard.

**Utilisateur autorisé (Principal)**
Personne ou système qui appelle l'application avec des permissions de lecture ou d'écriture des prêts.
*Cannot:* créer ou retourner un prêt sans la permission d'écriture, ni consulter des prêts sans la permission de lecture.
[ASSUMPTION] Il s'agit d'un employé de la bibliothèque, et non du membre lui-même.

## Key Terms

**Article empruntable (Loanable Item)**
Outil du catalogue, avec un nom, une catégorie et un coût de remplacement en cents.

**Prêt (Loan)**
Lien entre un membre et un article emprunté. Il est actif (Active) ou retourné (Returned).

**Date de retour (Due Date)**
Dernier jour pour rapporter l'article sans retard : 14 jours après le jour de l'emprunt, au fuseau de Montréal.

**En retard (Overdue)**
Prêt actif dont la date de retour est passée. Le jour même de la date de retour, il n'est pas en retard.
Un prêt retourné n'est jamais en retard, même s'il a été rapporté après la date.

**Retour (Return)**
Passage d'un prêt d'actif à retourné, avec l'heure du retour. Un prêt ne peut être retourné qu'une fois.
