# AI_NOTES — Traçabilité et analyse critique des tests assistés par IA

## 1. Outil IA utilisé
- **Modèle / Assistant :** Gemini
- **Usage :** Analyse de la spécification fonctionnelle (`SPEC_USER.md`), génération de scénarios de tests (nominaux, limites, erreurs) et aide à la relecture critique avant implémentation TDD.

---

## 2. Prompts utilisés

### Prompt initial (Génération des cas de tests)
> *« Voici la spécification fonctionnelle d'un module de gestion d'utilisateurs (`SPEC_USER.md`). Identifie toutes les règles métier et propose une liste structurée de cas de tests (nominaux, cas limites et cas d'erreur) pour les classes `User`, `Role` et `UserService`, sans écrire le code d'implémentation. »*

### Prompt amélioré (Comparaison et détection des angles morts)
> *« Compare les cas de tests évidents issus d'une lecture directe de la spécification avec les cas limites plus subtils que tu as générés. Distingue clairement ce qui relève strictement de la spécification des hypothèses supplémentaires hors périmètre. »*

### Prompt de relecture (Partie 3 — Post-écriture des tests)
> *« Relis ces tests unitaires et fonctionnels pour `User` et `UserService`. Quels cas manquent par rapport à `SPEC_USER.md` ? Les assertions sur les messages d'exception et la normalisation des données sont-elles suffisantes ? »*

---

## 3. Comparaison : Tests identifiés sans IA vs générés par l'IA

| Critère | Identification manuelle (Sans IA) | Génération assistée (Avec IA) |
| :--- | :--- | :--- |
| **Cas nominaux** | Couverture complète des cas standards (`Role.USER`, `Role.ADMIN`, `canAccessAdminArea()`, `UserService.register()`). | Identique, avec une nomenclature structurée par identifiants. |
| **Cas d'erreur** | Reprise directe des exemples invalides de la spec (`""`, `" "`, `"alice"`, `"alice@"`, `"@test.com"`, `"alice@test"`, `"alice@@test.com"`, `null`, mots de passe invalides). | Même base, enrichie par l'isolation systématique de chaque critère de `PasswordPolicy` (majuscule, minuscule, chiffre, caractère spécial, longueur). |
| **Cas limites (Edge cases)** | Vérification du `trim()` sur l'email et de la longueur minimale de 8 caractères pour le mot de passe. | Identification de cas subtils : email avec un point uniquement *avant* le `@` (`"alice.smith@domain"`), mot de passe contenant un espace comme caractère spécial non trimmé (`"Abcdef 1"`). |
| **Respect du périmètre** | Strictement aligné sur le texte de `SPEC_USER.md`. | Tendance à extrapoler des règles non demandées (validation RFC 5322 complète, unicité de l'email, hachage du mot de passe). |

---

## 4. Cas de tests proposés par l'IA

### Cas Nominaux
- **`USER-NOM-01`** : Instanciation d'un `User` avec `alice@test.com`, un mot de passe fort (`Abcdef1!`) et `Role.USER` → objet créé avec les valeurs attendues.
- **`USER-NOM-02`** : Instanciation d'un `User` avec `bob.smith@company.io`, un mot de passe fort et `Role.ADMIN` → `canAccessAdminArea()` retourne `true`.
- **`USER-NOM-03`** : Appel à `canAccessAdminArea()` sur un utilisateur ayant `Role.USER` → retourne `false`.
- **`SERVICE-NOM-01`** : Appel à `UserService.register(...)` avec des paramètres valides → retourne un `User` conforme aux données passées.

### Cas Limites
- **`USER-LIM-01` (Trim email)** : Email entouré d'espaces (`"  alice@test.com  "`) → accepté et normalisé en `"alice@test.com"`.
- **`USER-LIM-02` (Longueur exacte password = 8)** : Mot de passe de 8 caractères valides (`"Abcdef1!"`) → accepté.
- **`USER-LIM-03` (Espace comme caractère spécial)** : Mot de passe contenant un espace (`"Abcdef 1"`) → accepté (caractère non alphanumérique) et conservé **sans `trim()`**.
- **`USER-LIM-04` (Sous-domaines multiples)** : Email `"alice@sub.domain.co.uk"` → accepté (contient un seul `@` et au moins un `.` après le `@`).
- **`USER-LIM-05` (Point avant `@` uniquement)** : Email `"alice.smith@domain"` → rejeté (le `.` est situé avant le `@`, aucun après).
- **`USER-LIM-06` (Domaine minimal)** : Email `"a@b.c"` → accepté selon les règles syntaxiques de la spécification.

### Cas d'Erreur
- **`USER-ERR-01` à `08` (Emails invalides)** : `null`, `""`, `"   "`, `"alice"`, `"alice@"`, `"@test.com"`, `"alice@test"`, `"alice@@test.com"` → lèvent `IllegalArgumentException` avec le message `"email must be valid"`.
- **`USER-ERR-09` à `16` (Mots de passe invalides)** : `null`, `""`, `"        "` (8 espaces), `"Abc1!"` (< 8 caractères), `"abcdef1!"` (sans majuscule), `"ABCDEF1!"` (sans minuscule), `"Abcdefg!"` (sans chiffre), `"Abcdefg1"` (sans caractère spécial) → lèvent `IllegalArgumentException` avec le message `"password must be strong"`.
- **`USER-ERR-17` (Rôle manquant)** : `role = null` → lève `IllegalArgumentException` avec le message `"role must not be null"`.
- **`SERVICE-ERR-01` à `03` (Propagation service)** : `UserService.register(...)` appelé avec un email invalide, un mot de passe faible ou un rôle `null` → propage l'`IllegalArgumentException` correspondante.

### Cas supplémentaires suggérés par l'IA (Hors spécification)
- **`EXTRA-01`** : Validation d'emails avec domaines internationalisés (IDN) ou syntaxe RFC 5322 stricte (`alice@.com`).
- **`EXTRA-02`** : Vérification de l'unicité de l'email lors de deux appels successifs à `UserService.register(...)`.
- **`EXTRA-03`** : Vérification que le mot de passe stocké est haché.

---

## 5. Analyse critique et décisions humaines

### Tests conservés
- **Tous les cas nominaux et d'erreur standards** : ils couvrent 100 % des exigences explicites de `SPEC_USER.md` ainsi que les messages d'erreur minimaux attendus.
- **`USER-LIM-02` (taille = 8) et `USER-LIM-05` (`"alice.smith@domain"`)** : conservés car ils vérifient précisément les conditions aux bornes des algorithmes de validation (condition `>= 8` et recherche du `.` uniquement dans la sous-chaîne située après `@`).
- **`USER-LIM-03` (espace non trimmé dans le mot de passe)** : conservé car il teste directement la règle 3 de normalisation (*« Le password n'est pas modifié »*), évitant un copier-coller abusif du `trim()` appliqué à l'email.

### Tests rejetés
- **`EXTRA-01` (Validation RFC 5322 / IDN)** : rejeté car la spécification définit volontairement une règle simple (un seul `@` et au moins un `.` après le `@`). Ajouter une regex complexe ferait échouer des cas conformes à la spec ou introduirait de la sur-ingénierie.
- **`EXTRA-02` (Unicité de l'email dans `UserService`)** : rejeté car le service est sans état et sans base de données dans le périmètre de ce TP, et la spécification ne mentionne aucune gestion de doublons.
- **`EXTRA-03` (Hachage du mot de passe)** : rejeté car la section 3 de `SPEC_USER.md` impose explicitement que le mot de passe soit stocké sans modification.

### Conclusion sur l'usage de l'IA
L'IA s'est montrée efficace pour structurer rapidement la matrice de tests et débusquer des cas limites sur les chaînes de caractères (`trim`, position du `.`). En revanche, une validation humaine a été indispensable pour filtrer les extrapolations fonctionnelles qui auraient contredit la spécification.