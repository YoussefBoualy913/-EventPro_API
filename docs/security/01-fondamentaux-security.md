# Chapitre 1 — Fondamentaux de la sécurité Web

**Projet :** EventPro API  
**Formation :** Spring Security — Jour 1

# Introduction

La sécurité Web regroupe les mécanismes permettant de protéger une application contre les accès non autorisés et les attaques informatiques.

Dans EventPro, elle permet de protéger les événements, les réservations, les paiements et les informations des utilisateurs.

# 1.1. Authentification et autorisation

### 1. Authentification (Authentication)

**Définition :** L'authentification consiste à vérifier l'identité d'un utilisateur à partir de ses identifiants.

**Exemple :** Un client saisit son email et son mot de passe pour accéder à EventPro.

### 2. Autorisation (Authorization)

**Définition :** L'autorisation consiste à vérifier si un utilisateur possède les droits nécessaires pour effectuer une action.

**Exemple :** Un client authentifié ne peut pas créer un événement, car cette action est réservée aux organisateurs et aux administrateurs.

### 3. Différence entre HTTP 401 et HTTP 403

- **401 Unauthorized :** l'utilisateur n'est pas correctement authentifié.
- **403 Forbidden :** l'utilisateur est authentifié, mais ne possède pas les autorisations nécessaires.

**Exemple :**
- Un utilisateur sans identifiants tente de créer un événement : 401.
- Un client connecté tente de créer un événement : 403.

### 4. Rôles (Roles)

**Définition :** Un rôle représente une catégorie d'utilisateur qui regroupe plusieurs autorisations.

**Exemple EventPro :** ADMIN, ORGANISATEUR, CLIENT et AGENT_CONTROLE.

### 5. Permissions

**Définition :** Une permission représente une action précise qu'un utilisateur est autorisé à effectuer.

**Exemple :** `EVENT_CREATE` permet de créer un événement.

### 6. Authorities

**Définition :** Une authority représente un droit reconnu par Spring Security. Elle est représentée par l'interface `GrantedAuthority`.

**Exemple :** `ROLE_ADMIN` et `EVENT_CREATE`.

### 7. Principe du moindre privilège

**Définition :** Chaque utilisateur doit posséder uniquement les droits nécessaires pour effectuer ses tâches.

**Exemple :** Un agent de contrôle peut valider les billets, mais ne peut pas gérer les paiements.

# 1.2. Principales attaques Web

### 1. Brute Force

**Définition :** Une attaque qui consiste à essayer automatiquement plusieurs mots de passe jusqu'à trouver le bon.

**Exemple :** Un attaquant essaie plusieurs mots de passe pour accéder au compte administrateur d'EventPro.

**Protection :** Limitation des tentatives, Rate Limiting et mots de passe forts.

### 2. Cross-Site Scripting (XSS)

**Définition :** Une attaque qui consiste à injecter du code JavaScript malveillant dans une page Web.

**Exemple :** Un organisateur ajoute un script malveillant dans la description d'un événement.

**Protection :** Encodage des données, sanitization et Content Security Policy.

### 3. Cross-Site Request Forgery (CSRF)

**Définition :** Une attaque qui pousse un utilisateur authentifié à effectuer une action sans son consentement.

**Exemple :** Un administrateur connecté visite un site malveillant qui tente de supprimer un événement sur EventPro.

**Protection :** Token CSRF et configuration sécurisée des cookies.

### 4. Session Fixation

**Définition :** Une attaque qui consiste à imposer à une victime un identifiant de session connu par l'attaquant.

**Exemple :** Un attaquant pousse un administrateur à utiliser un identifiant de session qu'il connaît déjà.

**Protection :** Renouvellement de l'identifiant de session après authentification.

### 5. Session Hijacking

**Définition :** Une attaque qui consiste à récupérer l'identifiant d'une session valide pour usurper l'identité d'un utilisateur.

**Exemple :** Un attaquant récupère le cookie `JSESSIONID` d'un client EventPro.

**Protection :** HTTPS, cookies sécurisés et protection contre les attaques XSS.

### 6. Broken Object Level Authorization (BOLA)

**Définition :** Une vulnérabilité qui permet à un utilisateur d'accéder aux ressources d'un autre utilisateur sans autorisation.

**Exemple :** Un client modifie l'identifiant d'une réservation pour consulter celle d'un autre client.

**Protection :** Vérifier que chaque ressource appartient à l'utilisateur ou qu'il possède les droits nécessaires.

# 1.3. Sécurité des communications

### 1. HTTPS

**Définition :** HTTPS est la version sécurisée de HTTP qui utilise TLS pour protéger les communications entre le client et le serveur.

**Exemple :** Le navigateur communique avec EventPro via `https://api.eventpro.com`.

### 2. TLS

**Définition :** TLS est un protocole cryptographique qui sécurise les échanges de données sur un réseau.

**Exemple :** TLS protège les informations transmises entre le navigateur d'un client et le serveur EventPro.

### 3. Confidentialité

**Définition :** Elle garantit que seules les parties autorisées peuvent lire les données.

**Exemple :** Un attaquant ne peut pas lire les informations de paiement interceptées sur le réseau.

### 4. Intégrité

**Définition :** Elle garantit que les données ne sont pas modifiées sans détection pendant leur transmission.

**Exemple :** Un attaquant ne peut pas modifier les informations d'une réservation pendant leur transport sans que la modification soit détectée.

### 5. Authenticité

**Définition :** Elle permet de vérifier l'identité de l'interlocuteur.

**Exemple :** Le navigateur vérifie le certificat du serveur EventPro pour confirmer son identité.

### 6. HSTS

**Définition :** HSTS est un mécanisme qui oblige le navigateur à utiliser HTTPS pendant une durée définie.

**Exemple :** Après avoir reçu une politique HSTS, le navigateur utilise HTTPS pour accéder à EventPro.

### 7. Pourquoi HTTPS est indispensable pour HTTP Basic ?

**Définition :** HTTP Basic transmet les identifiants sous forme Base64, qui est un encodage et non un chiffrement.

**Exemple :** Un attaquant qui intercepte `Authorization: Basic ...` peut décoder la valeur et retrouver les identifiants. HTTPS protège ces données pendant leur transmission.

# 1.4. Sécurité des API REST

### 1. Pourquoi le frontend ne peut-il pas assurer seul la sécurité du backend ?

**Définition :** Le frontend est exécuté côté client et peut être inspecté ou manipulé. La sécurité doit donc être vérifiée côté backend.

**Exemple :** Un client contourne le frontend et envoie directement une requête POST pour créer un événement. Le backend doit refuser cette opération.

### 2. Postman et cURL

**Définition :** Postman et cURL sont des outils permettant d'envoyer directement des requêtes HTTP à une API sans passer par le frontend.

**Exemple :** Un utilisateur utilise Postman pour appeler directement `POST /api/v1/events`.

**Protection :** Vérifier l'authentification et les autorisations dans le backend.

### 3. OWASP API Security Top 10 (2023)

**Définition :** OWASP API Security Top 10 est une liste des dix principales catégories de vulnérabilités de sécurité des API.

| Référence | Vulnérabilité | Exemple EventPro |
|---|---|---|
| API1 | Broken Object Level Authorization | Consulter la réservation d'un autre client |
| API2 | Broken Authentication | Authentification insuffisante |
| API3 | Broken Object Property Level Authorization | Modifier le statut d'un événement sans droit |
| API4 | Unrestricted Resource Consumption | Envoyer trop de requêtes |
| API5 | Broken Function Level Authorization | Un client accède au dashboard ADMIN |
| API6 | Unrestricted Access to Sensitive Business Flows | Réserver automatiquement trop de billets |
| API7 | Server Side Request Forgery | Importer une image depuis une URL interne |
| API8 | Security Misconfiguration | Laisser un endpoint administratif public |
| API9 | Improper Inventory Management | Conserver une ancienne API non sécurisée |
| API10 | Unsafe Consumption of APIs | Accepter une réponse de paiement externe sans vérification |

### 4. Defense in Depth (Défense en profondeur)

**Définition :** C'est une stratégie qui consiste à utiliser plusieurs couches de sécurité pour protéger une application.

**Exemple EventPro :** L'application combine l'authentification, les rôles, les permissions, les contrôles métier et la sécurité de la base de données.

# Conclusion

La sécurité d'une API REST repose sur plusieurs mécanismes complémentaires : l'authentification, l'autorisation, la protection contre les attaques Web et la sécurisation des communications.

Dans EventPro, ces mécanismes permettent de protéger les utilisateurs, les événements, les réservations et les paiements.

# Sources documentaires

1. OWASP API Security Top 10 (2023) : https://owasp.org/www-project-api-security/
2. OWASP Authentication Cheat Sheet : https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html
3. OWASP XSS Prevention : https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html
4. OWASP CSRF Prevention : https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Request_Forgery_Prevention_Cheat_Sheet.html
5. OWASP Session Management : https://cheatsheetseries.owasp.org/cheatsheets/Session_Management_Cheat_Sheet.html
6. MDN TLS : https://developer.mozilla.org/en-US/docs/Web/Security/Defenses/Transport_Layer_Security
7. RFC 6797 — HSTS : https://www.rfc-editor.org/rfc/rfc6797

**Fin du chapitre 1 — Jour 1**