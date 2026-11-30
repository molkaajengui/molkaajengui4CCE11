# TP Vehicule : DTO avec MapStruct, méthodes Keywords, jointures JPQL et validation

## Réponses aux questions

### Question 1 : `VehiculeResponseDTO` contient l'`id` et le `statut`, alors que `VehiculeRequestDTO` ne les contient pas. Pourquoi ?
- **`id`** : l'identifiant est généré automatiquement côté base de données (`@GeneratedValue(strategy = GenerationType.IDENTITY)`). Le client ne doit pas le choisir ni le fournir à la création (ce qui évite toute usurpation ou écrasement d'un enregistrement existant). En revanche, lors de la consultation (`VehiculeResponseDTO`), l'identifiant est indispensable pour identifier la ressource et construire les appels suivants (`GET`, `PUT`, `DELETE`).
- **`statut`** : le statut initial d'un véhicule nouvellement créé est une règle métier imposée par le serveur (`DISPONIBLE`, fixé via `@Mapping(target = "statut", constant = "DISPONIBLE")` dans `VehiculeMapper`), et ses transitions ultérieures (`LOUE`, `MAINTENANCE`) résultent d'opérations métier dédiées, pas d'une saisie libre à la création.

### Question 2 : Pourquoi la conversion `toDto` doit-elle s'exécuter dans la méthode `@Transactional` du service et pas dans le contrôleur ?
- Dans `Vehicule`, la collection `equipements` est chargée en mode paresseux (`FetchType.LAZY` par défaut sur `@ManyToMany`).
- Lorsque `vehiculeMapper.toDto(vehicule)` s'exécute, MapStruct appelle `vehicule.getEquipements()` et `equipement.getLibelle()`.
- Si cette conversion avait lieu dans le contrôleur, la transaction et la session Hibernate (`EntityManager`) du service seraient déjà fermées (sauf anti-pattern Open Session in View), provoquant une **`LazyInitializationException`**.
- En exécutant `toDto` à l'intérieur de la méthode `@Transactional(readOnly = true)` du service (et encore mieux avec le `LEFT JOIN FETCH` de `findByIdAvecEquipements`), la session Hibernate est active, les associations sont chargées proprement et le contrôleur ne manipule jamais d'entité JPA.

### Question 3 : Pourquoi place-t-on les contraintes de validation sur le DTO de requête plutôt que sur l'entité `Vehicule` ?
1. **Séparation des responsabilités (couches API vs persistance)** : les règles de saisie d'un endpoint d'entrée (ex. `agenceId` obligatoire, format d'immatriculation à la création) appartiennent au contrat HTTP d'entrée (`VehiculeRequestDTO`), qui peut différer selon les cas d'usage (création vs mise à jour partielle vs import).
2. **Validation précoce (*fail-fast*)** : placer `@Valid` sur le DTO dans le contrôleur rejette la requête en HTTP `400 Bad Request` dès la couche web, avant même d'atteindre le service, d'ouvrir une transaction ou d'interagir avec Hibernate.
3. **Éviter les effets de bord JPA** : les annotations Bean Validation sur une entité sont ré-exécutées par Hibernate lors des phases `persist`/`merge`, ce qui peut bloquer des opérations internes légitimes (ex. véhicule créé sans agence lors d'une désaffectation, ou données historiques déjà en base).

---

## Comparaison des requêtes SQL : `findById` classique vs J7 (`findByIdAvecEquipements`)

- **Avec `findById(id)` standard** :
  1. Hibernate exécute une première requête `SELECT` sur `vehicule` (avec jointure `agence` car `@ManyToOne` est `EAGER` par défaut).
  2. Puis, lorsque `VehiculeMapper.toDto` parcourt `vehicule.getEquipements()`, Hibernate déclenche une **deuxième requête SQL** vers `vehicule_equipements` et `equipement` pour charger la collection `LAZY`.
- **Avec J7 (`SELECT v FROM Vehicule v LEFT JOIN FETCH v.agence LEFT JOIN FETCH v.equipements WHERE v.idVehicule = :id`)** :
  - Hibernate génère **une seule requête SQL** avec `LEFT JOIN` sur `agence`, `vehicule_equipements` et `equipement`, éliminant les requêtes supplémentaires (problème N+1) tout en garantissant le chargement complet des données nécessaires à `VehiculeResponseDTO`.
