# Toolshed

Backend Kotlin / Spring Boot d'une bibliothèque de prêt d'outils. Données en mémoire, sans base de données.
Échanges, specs et scénarios en **français**. Code, noms de tests et messages d'erreur en **anglais**, comme l'existant.

## Commandes (PowerShell, à la racine)

| But | Commande |
|---|---|
| Un seul test, pendant le travail | `.\gradlew test --tests "*LoanTest"` |
| Corriger le style | `.\gradlew ktlintFormat` |
| Tout vérifier (compilation, ktlint, tests) | `.\gradlew build` |
| Démarrer l'application | `.\gradlew bootRun` |
| Démarrer sur un autre port (2e worktree) | `.\gradlew bootRun --args='--server.port=8081'` |

Avant chaque commit : `ktlintFormat`, puis `build`. Ne jamais dire qu'un ticket est terminé sans un `build` réussi.
JDK 25 requis. Les avertissements `sun.misc.Unsafe` sont sans conséquence.

## Architecture

`api ─► usecases ─► domain ◄─ infra`, découpée par domaine (`loan`, `item`, `member`).

- `domain/` : règles d'affaires et interfaces de persistance. Aucune dépendance vers `api`, `usecases` ou `infra`.
- `usecases/` : une classe par opération, avec une méthode `execute`. La permission est vérifiée en premier.
- `api/` : controllers et DTO, sans règle d'affaires.
- `infra/` : modèles, assemblers et dépôts en mémoire.

### SOLID

Appliquer ces règles au code ajouté ou modifié par le ticket, sans remanier le reste.

- **S, responsabilité unique** : une classe n'a qu'une raison de changer. Règle d'affaires dans `domain`, orchestration dans
  `usecases`, conversion dans l'assembler ou le mapper.
- **O, ouvert-fermé** : une nouvelle variante (autre stockage, par exemple) est une nouvelle classe derrière l'interface
  existante. Corriger un bug ou changer une règle se fait dans la classe concernée.
- **L, substitution de Liskov** : toute implémentation tient les promesses de son interface : mêmes exceptions, rien
  d'enregistré en cas d'échec, même atomicité. Écrire ces promesses dans la KDoc de l'interface quand la signature ne les dit pas.
- **I, ségrégation des interfaces** : une interface n'expose que ce que ses appelants utilisent. Pas de méthode « au cas où ».
- **D, inversion des dépendances** : un use case reçoit par son constructeur des interfaces du domaine, jamais une classe
  d'`infra`.

SOLID ne justifie pas d'abstraction sans besoin actuel : pas d'interface pour une classe qui n'a qu'une implémentation, sauf
à la frontière entre `domain` et `infra`.

## Conventions

- Le temps vient toujours du `Clock` injecté : `Instant.now(clock)`, `LocalDate.now(clock)`. Fuseau : `America/Montreal`.
- Les objets du domaine sont immuables : `copy(...)`, invariants dans `init`, création par `create(...)`.
- Les montants sont en cents, dans un `Long`.
- Corps de fonction en bloc avec `return` explicite.
- Suppression logique : un dépôt ignore les lignes dont `deletedAt` n'est pas nul.
- Tests : JUnit 5, AssertJ, MockK. Nom : `` `given ..., when ..., should ...` ``. Constantes dans le `companion object`.
- Données de test : fixtures de `lib/fixture` (`loanFixture { withDueDate(...) }`), à étendre au besoin.

## Pièges

- Toute nouvelle `DomainException` doit être ajoutée à `statusFor` dans `RestExceptionHandler`, sinon l'API répond 500.
- Un champ ajouté à `Loan` touche aussi `LoanModel`, `LoanAssembler`, `LoanFixture` et, s'il est exposé, `LoanMapper`.
- Aucun endpoint ne crée de membre ni d'article, et il n'y a pas de données initiales : créer un prêt par HTTP répond 404.
  Prouver un comportement par des tests.

## Méthode de travail

L'utilisateur décide à chaque **STOP** : présenter le résultat, puis attendre son accord. Ne pas enchaîner.

1. **Backlog** : copier chaque ticket tel quel dans `backlog/<ID>.md`.
2. **Tri** : agent `triage-backlog`. Créer ensuite l'artefact de suivi. **STOP**
3. **Clarification** : agent `clarification-tickets` sur les tickets retenus. Ajouter les réponses du PO à la fin de
   `backlog/<ID>.md`, sous `## Réponses du PO`. **STOP**
4. **Lancement** : committer `backlog/`, puis ouvrir au plus **2 tickets à la fois**, un worktree et une branche
   `<type>/<ID>-<sujet>` par ticket.
5. **Réalisation** : les étapes ci-dessous.
6. **Intégration** : une branche à la fois. Mettre la seconde à jour sur la première et relancer `build` avant de l'intégrer.

### Réalisation d'un ticket

Les mêmes étapes pour tous les tickets, bugs compris, même si le comportement attendu semble clair. Toujours une spec, et
aucun code avant l'accord sur la spec, puis sur les cas de test. Pour un petit bug, la spec est courte, mais elle existe.
L'artefact de la spec, celui des tests et le STOP qui suit chacun sont obligatoires.

1. `/spec-driven-development:defining-specs backlog/<ID>.md`, en français.
2. Artefact d'une page : la fonctionnalité en mots simples, ce que la spec couvre, les inconnues restantes. **STOP**,
   puis commit et push de la spec.
3. `/spec-driven-development:defining-test-scenarios specs/<nom>.md F-XX`, en français.
4. Agent `contre-revue-scenarios`. Artefact des tests, cas prévus : y présenter aussi les manques. **STOP**, ajouter ceux
   qui sont retenus, puis commit et push.
5. Implémentation : agent `implementation-ticket` (Sonnet 5.5), un seul à la fois par worktree. Lui donner l'ID du ticket, le
   chemin du worktree et ceux de la spec et des scénarios. Il écrit les tests, les voit échouer, code le minimum, relit son
   diff selon la section SOLID et lance `build`. S'il rapporte une question, la régler avant de le relancer.
6. Vérification par la session principale : relire le diff et relancer `build`, sans se fier au seul rapport de l'agent.
   Renvoyer les corrections au même agent. Artefact des tests, cas vérifiés. **STOP** : y signaler aussi les écarts SOLID
   laissés et pourquoi. Ensuite, commit et push.

### Règles pour les deux skills

Elles remplacent les consignes contraires des skills.

- **Une seule ronde de questions** par skill, puis s'arrêter. Le reste devient `[ASSUMPTION]`.
- Une question d'affaires sans réponse va au PO, elle ne se devine pas.
- Portée : le ticket seulement. Viser 1 à 3 fonctionnalités par spec et 10 scénarios au plus par fonctionnalité.
- Ne pas modifier `specs/glossary.md` dans un worktree de ticket : noter les nouveaux termes dans la spec.

### Artefact de suivi

- Un seul artefact privé, une ligne par ticket : ID, titre, type, priorité, état, branche, prochaine action, question PO en attente.
- États : `À trier`, `Question PO`, `Prêt`, `Specs`, `Tests`, `En cours`, `À réviser`, `Terminé`, `Reporté`.
- Le mettre à jour dès qu'un ticket change d'étape, avant de commencer l'étape suivante.
- Seule la session principale le modifie. Une session de ticket lui rapporte son état.

### Artefact des tests

Un artefact privé d'une page par ticket, pour réviser les tests sans les lire ligne par ligne.
Toujours le créer, qu'il manque des tests ou non. S'il n'en manque aucun, l'écrire et dire ce qui a été vérifié.
C'est la même page, montrée deux fois :

1. **Avant le code, cas prévus** : les cas à tester et ceux qui manquent, marqués « prévu ». Aucun résultat de test.
2. **Après le `build`, juste avant la révision, cas vérifiés** : chaque cas prévu devient « réussi », « échoué » ou
   « pas fait ». Signaler les cas ajoutés ou abandonnés en cours de route, avec la raison.

Contenu :

- **Cas couverts**, groupés par résultat : la situation en mots simples, le résultat attendu et, après le code, le fichier
  et la ligne du test.
- **Cas non couverts** : pourquoi, et une recommandation (ajouter ou laisser). L'utilisateur décide.
- **À ouvrir soi-même** : un ou deux tests, les plus risqués, pour confirmer que le résumé dit vrai.
- Ne marquer « réussi » que des tests qui existent et qui ont roulé. Indiquer le résultat du dernier `build`.
- Le mettre à jour dès qu'un test change.

### Commits

Petits et fréquents, au format `<type>(<ID>): <résumé>`, avec `feat`, `fix`, `test`, `docs`, `refactor` ou `chore`.
