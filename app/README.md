# ⚡ EnergyCoach
## Application mobile intelligente de gestion des tâches basée sur les niveaux d’énergie

<p align="center">
  <strong>Projet de Développement Mobile — Android</strong><br>
  Université de Sfax — Faculté des Sciences de Sfax<br>
  Année universitaire 2026–2027
</p>

**Développé par :**
- Maymana Amara
- Nouha Saidi

**Type de projet :** Projet universitaire — Développement Mobile  
**Année universitaire :** 2026–2027  
**Établissement :** Université de Sfax  
**Faculté :** Faculté des Sciences de Sfax

---

<p align="center">
  <strong>EnergyCoach — Work Smarter, Respect Your Energy. ⚡</strong><br>
  <em>Organize your tasks. Understand your energy. Improve your productivity.</em>
</p>
---

## 1. Présentation générale du projet

**EnergyCoach** est une application mobile Android conçue pour améliorer l'organisation quotidienne en tenant compte du niveau d'énergie et de fatigue de l'utilisateur.

Les applications classiques de gestion des tâches permettent généralement d'enregistrer des activités, de définir des priorités et de suivre leur avancement. Cependant, elles ne prennent pas nécessairement en considération l'état énergétique de l'utilisateur au moment où il doit réaliser une tâche.

EnergyCoach propose une approche différente : au lieu de planifier les activités uniquement selon leur priorité ou leur échéance, l'application cherche également à tenir compte de la capacité de l'utilisateur à les accomplir.

L'objectif est de l'aider à mieux répartir ses efforts, à identifier les tâches adaptées à son état actuel et à organiser sa journée de manière plus équilibrée.

**Principe fondamental :** une tâche importante n'est pas toujours une tâche adaptée au niveau d'énergie disponible à un instant donné.

---

## 2. Problématique et motivation

Dans la vie quotidienne, les étudiants et les personnes actives doivent gérer plusieurs tâches simultanément : études, projets, travail personnel et activités quotidiennes.

Cette organisation peut devenir difficile lorsque :
- Plusieurs tâches importantes doivent être réalisées dans la même journée.
- Le niveau de fatigue varie au cours de la journée.
- Certaines tâches nécessitent davantage de concentration que d'autres.
- Une mauvaise répartition des efforts peut réduire la productivité.

EnergyCoach cherche donc à répondre à la question suivante :

**Comment une application mobile peut-elle aider un utilisateur à organiser ses tâches en tenant compte de son niveau d'énergie et de sa fatigue ?**

La solution proposée combine la gestion des tâches, le suivi de l'énergie et un mécanisme de recommandation.

---

## 3. Objectifs du système

Les principaux objectifs d'EnergyCoach sont :

1. Faciliter la création et la gestion des tâches quotidiennes.
2. Permettre à l'utilisateur de renseigner son niveau d'énergie et de fatigue.
3. Prendre en considération certaines informations personnelles, notamment la durée du sommeil.
4. Classer les tâches selon leur priorité et leur état.
5. Proposer des tâches compatibles avec le niveau d'énergie disponible.
6. Conserver les informations localement afin de retrouver les données après la fermeture de l'application.
7. Proposer une expérience mobile simple et accessible.

---

## 4. Fonctionnalités principales

### 4.1. Gestion des tâches — Task Management

Cette fonctionnalité permet à l'utilisateur d'organiser ses activités quotidiennes.

L'utilisateur peut notamment :
- Ajouter une nouvelle tâche.
- Consulter la liste des tâches enregistrées.
- Définir une priorité.
- Suivre l'état d'avancement d'une tâche.
- Organiser ses activités selon leur importance.

Les niveaux de priorité prévus dans le projet sont :

| Priorité | Signification |
|---|---|
| URGENTE | Tâche nécessitant une attention immédiate |
| HAUTE | Tâche très importante |
| MOYENNE | Tâche d'importance intermédiaire |
| BASSE | Tâche pouvant être réalisée ultérieurement |

Les états de suivi comprennent :

- `A_FAIRE` : tâche non commencée.
- `EN_COURS` : tâche en cours de réalisation.
- `TERMINEE` : tâche achevée.
- `ANNULEE` : tâche annulée.

### 4.2. Suivi du niveau d'énergie — Energy Tracking

EnergyCoach permet à l'utilisateur de renseigner des informations relatives à son état quotidien.

Les informations concernées comprennent :
- Le niveau d'énergie.
- Le niveau de fatigue.
- La durée du sommeil.
- Un commentaire personnel facultatif.

Ces informations constituent des éléments utiles pour adapter les recommandations aux conditions de l'utilisateur.

Le niveau d'énergie est notamment représenté sur une échelle de 1 à 5.

| Niveau | Interprétation |
|---|---|
| 1 | Énergie très faible |
| 2 | Énergie faible |
| 3 | Énergie moyenne |
| 4 | Bonne énergie |
| 5 | Énergie très élevée |

### 4.3. Système de recommandation — CoachIA

L'une des fonctionnalités importantes du projet est le composant Java nommé `CoachIA`.

Son rôle est d'aider l'utilisateur à identifier les tâches qui correspondent le mieux à son niveau d'énergie.

Le système prend en considération les informations disponibles, notamment :
- Le niveau d'énergie.
- Les caractéristiques de la tâche.
- Le niveau de priorité.
- Le score de compatibilité calculé par la logique de recommandation.

Le fonctionnement général peut être représenté ainsi :

1. L'utilisateur renseigne son niveau d'énergie.
2. L'application récupère les tâches disponibles.
3. Le composant `CoachIA` analyse les informations nécessaires.
4. Un score de compatibilité est calculé pour les tâches.
5. Les tâches peuvent être recommandées selon leur compatibilité.

**Précision technique :** la logique de recommandation actuelle est présentée comme un mécanisme basé sur des règles et des calculs de compatibilité en Java. Elle ne doit pas être confondue avec un modèle de Machine Learning entraîné sur un dataset.

### 4.4. Organisation et planification

Le projet vise également à faciliter l'organisation des activités en considérant les priorités et les niveaux d'énergie.

Cette approche permet de distinguer :
- Les tâches prioritaires.
- Les tâches adaptées à une énergie élevée.
- Les tâches moins exigeantes.
- Les activités pouvant être reportées.

La disponibilité des fonctionnalités avancées de planification dépend de leur intégration effective dans la version finale de l'application.

---

## 5. Scénario de fonctionnement de l'application

Voici un exemple illustrant le fonctionnement général d'EnergyCoach.

**Situation :** un étudiant possède trois tâches à réaliser :

| Tâche | Priorité | Exigence énergétique indicative |
|---|---|---|
| Réviser le Machine Learning | HAUTE | Élevée |
| Répondre aux e-mails | MOYENNE | Faible |
| Organiser ses documents | BASSE | Faible |

L'étudiant indique que son niveau d'énergie est de 2/5.

Le système de recommandation peut alors favoriser les tâches moins exigeantes, tout en conservant la priorité des tâches dans son analyse.

Lorsque son niveau d'énergie augmente, les tâches nécessitant davantage de concentration peuvent devenir plus adaptées.

Cet exemple illustre le principe du système ; les recommandations exactes dépendent des règles et des paramètres implémentés dans `CoachIA`.

---

## 6. Architecture technique

L'application repose sur une organisation en composants ayant chacun une responsabilité particulière.

### 6.1. Couche présentation — Presentation Layer

Cette couche correspond à l'interface utilisateur Android.

Elle permet :
- D'afficher les informations.
- De récupérer les actions de l'utilisateur.
- De naviguer entre les différentes activités.
- De présenter les tâches et les informations énergétiques.

Les interfaces sont développées avec XML et les activités sont développées en Java.

### 6.2. Couche logique métier — Business Logic Layer

Cette couche contient les traitements et les règles de fonctionnement de l'application.

Elle comprend notamment :
- La gestion des tâches.
- Le traitement des informations énergétiques.
- Les calculs de compatibilité.
- La logique de recommandation de `CoachIA`.

### 6.3. Couche accès aux données — Data Layer

Cette couche assure la communication entre l'application et le stockage local.

Elle permet de :
- Enregistrer les tâches.
- Récupérer les informations enregistrées.
- Modifier les données.
- Centraliser les opérations d'accès aux données.

Les classes Repository servent à organiser cet accès et à limiter le couplage entre l'interface et la base de données.

### 6.4. Schéma conceptuel de l'architecture

```text
             UTILISATEUR
                   |
                   v
        +----------------------+
        |   Interface Android  |
        |     Java + XML       |
        +----------------------+
                   |
                   v
        +----------------------+
        |    Couche Métier     |
        |                      |
        | - Gestion des tâches |
        | - Suivi énergétique  |
        | - CoachIA            |
        +----------------------+
                   |
                   v
        +----------------------+
        |     Repository      |
        |  Accès aux données  |
        +----------------------+
                   |
                   v
        +----------------------+
        |   Stockage local     |
        |    SQLite / Room     |
        +----------------------+
```

*Ce schéma représente l'organisation conceptuelle du système. Il ne constitue pas une reproduction exacte de toutes les dépendances du code source.*

---

## 7. Technologies et outils utilisés

| Technologie | Utilisation dans le projet |
|---|---|
| Java | Développement de la logique de l'application |
| XML | Conception des interfaces Android |
| Android Studio | Environnement de développement |
| SQLite | Système de base de données locale |
| Room | Abstraction et gestion de la persistance SQLite |
| Gradle | Gestion de la configuration et de la compilation |
| Android SDK | Développement et exécution sur Android |

### Pourquoi Java ?

Java a été choisi pour développer les fonctionnalités de l'application, gérer les événements, organiser les classes et implémenter la logique métier.

### Pourquoi XML ?

XML permet de séparer la conception des interfaces graphiques de la logique programmée en Java.

### Pourquoi SQLite et Room ?

Le stockage local permet de conserver les données sans nécessiter obligatoirement un serveur distant.

Room fournit une couche d'abstraction au-dessus de SQLite et facilite l'organisation des opérations de persistance grâce à ses composants.

---

## 8. Gestion de la base de données

La persistance des données constitue un élément important d'EnergyCoach.

Le projet utilise une base de données locale. Room repose principalement sur trois composants :

**Entity**

Une Entity représente une table de la base de données. Elle définit la structure des informations à conserver.

**DAO — Data Access Object**

Le DAO définit les opérations permettant d'accéder aux données : insertion, consultation, modification et suppression.

**Repository**

Le Repository centralise l'accès aux données et fournit une interface plus organisée aux autres composants de l'application.

### Schéma général du fonctionnement

```text
Activity
   |
   v
Repository
   |
   v
DAO
   |
   v
Room Database
   |
   v
SQLite
```

Cette organisation permet de séparer la présentation, les opérations d'accès aux données et le stockage.

---

## 9. Organisation du projet

Les principaux composants identifiés dans le développement comprennent :

| Classe / composant | Responsabilité |
|---|---|
| `MainActivity` | Point d'entrée et interface principale |
| `EnergyActivity` | Saisie des informations énergétiques |
| `TasksActivity` | Affichage et gestion des tâches |
| `AddTaskActivity` | Création d'une tâche |
| `CoachIA` | Logique de recommandation |
| `TacheRepository` | Accès aux données des tâches |
| `DatabaseHelper` | Gestion de la base SQLite dans l'ancienne organisation |
| `TacheEntity` | Représentation des tâches avec Room |
| `UtilisateurEntity` | Représentation des utilisateurs avec Room |
| `PicEnergieEntity` | Représentation des informations relatives aux pics d'énergie |
| `EnergieLogRepository` | Accès aux informations de suivi énergétique |

*La liste doit être adaptée à la version finale du code source. Certains composants peuvent être en cours de migration ou d'intégration.*

---

## 10. Installation et exécution

### Prérequis

- Android Studio.
- Android SDK.
- JDK compatible avec la configuration Gradle du projet.
- Un émulateur Android ou un appareil physique.

### Procédure d'installation

1. Récupérer le dépôt GitHub du projet :

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

2. Ouvrir le dossier du projet dans Android Studio.

3. Attendre la synchronisation Gradle.

4. Vérifier que le SDK Android nécessaire est installé.

5. Démarrer un émulateur ou connecter un appareil Android.

6. Cliquer sur **Run** pour compiler et exécuter l'application.

---

## 11. Limites actuelles et perspectives d'amélioration

EnergyCoach constitue une première solution d'organisation basée sur l'énergie de l'utilisateur.

Plusieurs améliorations peuvent être envisagées :

- Intégrer un véritable modèle de Machine Learning pour personnaliser les recommandations.
- Analyser l'évolution du niveau d'énergie au fil des jours.
- Ajouter des statistiques de productivité.
- Développer un calendrier intelligent.
- Ajouter des notifications et des rappels.
- Améliorer la personnalisation des recommandations.
- Étudier l'intégration de données historiques pour adapter progressivement les suggestions.

Ces améliorations permettraient de faire évoluer EnergyCoach vers un système de planification plus personnalisé.

---

## 12. Conclusion

EnergyCoach propose une approche de gestion des tâches qui ne se limite pas à la définition de priorités et au suivi des activités.

En prenant également en considération le niveau d'énergie et la fatigue, l'application cherche à proposer une organisation quotidienne plus adaptée aux capacités de l'utilisateur.

Ce projet permet de mettre en pratique plusieurs concepts fondamentaux du développement mobile : programmation orientée objet avec Java, conception d'interfaces avec XML, gestion des activités Android, persistance locale des données et séparation des responsabilités entre les différentes couches de l'application.

Il constitue également une base pour l'intégration future de mécanismes de recommandation plus avancés.

---

