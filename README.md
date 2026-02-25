# Système de Supervision Multi-Agents

![Java](https://img.shields.io/badge/Java-17+-orange)
![License](https://img.shields.io/badge/License-MIT-blue)
![Status](https://img.shields.io/badge/Status-Active-green)

> Système de supervision distribué en temps réel pour la surveillance de machines via agents autonomes.

---

## Table des Matières

- [Vue d'ensemble](#vue-densemble)
- [Fonctionnalités](#fonctionnalités)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Installation](#installation)
- [Utilisation](#utilisation)
- [Configuration](#configuration)
- [Captures d'écran](#captures-décran)
- [Contribution](#contribution)
- [Licence](#licence)

---

##  Vue d'ensemble

Ce projet est un **système de supervision distribué** permettant de surveiller en temps réel plusieurs machines via des agents autonomes. Les données (CPU, RAM, Disque) sont collectées, centralisées et visualisées dans une interface graphique intuitive.

### Problématiques résolues :
- Surveillance simultanée de plusieurs machines
- Détection précoce des anomalies (CPU/RAM/Disque)
- Centralisation des métriques dans une interface unique
- Alertes instantanées en cas de dépassement de seuils

---

## Fonctionnalités

### Agents de Surveillance
- Lecture des métriques système en temps réel (CPU, RAM, Disque)
- Envoi automatique des données toutes les 5 secondes (UDP)
- Détection locale des anomalies avec seuils configurables
- Alertes instantanées via TCP en cas de dépassement

### Serveur Central
- Réception des données de multiples agents (UDP)
- Réception des alertes critiques (TCP)
- Stockage en mémoire + historique complet
- Exposition des données via RMI pour l'interface graphique
- Nettoyage automatique des agents inactifs (timeout 10s)

### Interface Graphique
- Dashboard temps réel avec vue d'ensemble des agents
- Graphiques d'évolution (CPU, RAM, Disque)
- Tableau des alertes avec filtrage par agent
- Export des données (CSV) et rapports (TXT/PDF)
- Authentification multi-utilisateurs (Admin/Utilisateur)
- Calcul de statistiques (moyennes, min, max)

---

##  Architecture
```
┌─────────────┐         ┌──────────────┐        ┌─────────────────┐
│   AGENTS    │         │   SERVEUR    │        │   INTERFACE     │
│  (Machines) │ ──UDP──>│   CENTRAL    │ ──RMI─>│   GRAPHIQUE     │
│             │ ──TCP──>│              │        │                 │
└─────────────┘         └──────────────┘        └─────────────────┘
  Surveillance          Centralisation            Visualisation
```

### Composants :

####  Agent
- **MoniteurSysteme** : Lecture des métriques (OperatingSystemMXBean)
- **EnvoyeurDonnees** : Communication UDP (envoi toutes les 5s)
- **DetecteurAlertes** : Détection et alertes TCP

####  Serveur
- **RecepteurUDP** : Collecte des données normales
- **ServeurTCP** : Réception des alertes urgentes
- **ServeurRMI** : Exposition API pour l'interface

####  Interface
- **MainWindow** : Fenêtre principale
- **PanneauAgents** : Liste des agents en temps réel
- **PanneauGraphiques** : Visualisation graphique

---

##  Technologies

| Technologie | Usage |
|-------------|-------|
| **Java 17+** | Langage principal |
| **Java RMI** | Communication serveur-interface |
| **UDP** | Transmission rapide des données |
| **TCP** | Transmission fiable des alertes |
| **Java Swing** | Interface graphique |
| **JFreeChart** | Graphiques temps réel |
| **OperatingSystemMXBean** | Lecture métriques système |

---

##  Installation

### Prérequis
- Java JDK 17 ou supérieur
- Git (pour cloner le projet)

### Étapes

1. **Cloner le repository**
```bash
git clone https://github.com/votre-username/SystemeSupervision.git
cd SystemeSupervision
```

2. **Compiler le projet**
```bash
javac -d out src/**/*.java
```

3. **Créer les JAR exécutables** (optionnel)
```bash
# Pour le serveur
jar cfe ServeurCentral.jar serveur.ServeurCentral -C out .

# Pour l'agent
jar cfe Agent.jar agent.Agent -C out .

# Pour l'interface
jar cfe Interface.jar interface_utilisateur.MainWindow -C out .
```

---

## Utilisation

### Démarrer le Serveur Central
```bash
# Depuis le code source
java -cp out serveur.ServeurCentral

# Ou depuis le JAR
java -jar ServeurCentral.jar
```

**Commandes disponibles :**
- `list` : Afficher les agents connectés
- `alertes` : Afficher les alertes reçues
- `quit` : Arrêter le serveur

---

### Démarrer un Agent (sur chaque machine à surveiller)
```bash
# Depuis le code source
java -cp out agent.Agent

# Ou depuis le JAR
java -jar Agent.jar

# Avec un nom personnalisé
java -jar Agent.jar MonServeur1
```

**Commandes :**
- `quit` : Arrêter l'agent

---

### Lancer l'Interface Graphique
```bash
# Depuis le code source
java -cp out interface_utilisateur.MainWindow

# Ou depuis le JAR
java -jar Interface.jar
```

**Identifiants par défaut :**
- Admin : `admin` / `admin123`
- Utilisateur : `user` / `user123`

---

## Configuration

Le fichier `utils/Configuration.java` contient les paramètres :
```java
// Adresse du serveur
public static final String SERVEUR_HOST = "localhost";

// Ports
public static final int PORT_UDP = 9876;    // Données normales
public static final int PORT_TCP = 9999;    // Alertes
public static final int PORT_RMI = 1099;    // Interface graphique

// Intervalles
public static final int INTERVALLE_ENVOI = 5000;  // 5 secondes

// Seuils d'alertes
public static final double SEUIL_CPU = 80.0;      // 80%
public static final double SEUIL_MEMOIRE = 85.0;  // 85%
public static final double SEUIL_DISQUE = 90.0;   // 90%
```

---

## Captures d'écran

### Dashboard Principal
![Dashboard](docs/screenshots/dashboard.png)

### Graphiques d'Évolution
![Graphiques](docs/screenshots/graphiques.png)

### Tableau des Alertes
![Alertes](docs/screenshots/alertes.png)

---

## Diagramme d'Architecture
```
┌─────────────────────────────────────────────────────────┐
│                    AGENT (Machine)                      │
│  ┌────────────┐  ┌──────────────┐  ┌───────────────┐  │
│  │ Moniteur   │→│  Envoyeur    │→│  Détecteur    │  │
│  │ Système    │  │  Données     │  │  Alertes      │  │
│  └────────────┘  └──────────────┘  └───────────────┘  │
└────────────┬─────────────┬──────────────────────────────┘
             │ UDP         │ TCP
             ↓             ↓
┌─────────────────────────────────────────────────────────┐
│              SERVEUR CENTRAL                            │
│  ┌────────────┐  ┌──────────────┐  ┌───────────────┐  │
│  │ Récepteur  │  │  Serveur     │  │  Serveur      │  │
│  │ UDP        │  │  TCP         │  │  RMI          │  │
│  └────────────┘  └──────────────┘  └───────────────┘  │
│         │              │                   │            │
│         └──────────────┴───────────────────┘            │
│                        ↓                                │
│         Collections Partagées (Map, List)               │
└─────────────────────────┬───────────────────────────────┘
                          │ RMI
                          ↓
┌─────────────────────────────────────────────────────────┐
│           INTERFACE GRAPHIQUE                           │
│  ┌────────────┐  ┌──────────────┐  ┌───────────────┐  │
│  │ Dashboard  │  │  Graphiques  │  │  Alertes      │  │
│  └────────────┘  └──────────────┘  └───────────────┘  │
└─────────────────────────────────────────────────────────┘
```

---

## Développement

### Structure du Code
```
src/
├── agent/              # Agents de surveillance
├── serveur/            # Serveur central
├── interface_utilisateur/  # Interface graphique
├── modele/             # Classes de données (POJOs)
└── utils/              # Utilitaires (config, logger, export)
```

### Ajouter un Nouvel Agent

1. Compiler le projet
2. Copier le JAR sur la nouvelle machine
3. Modifier `Configuration.java` si nécessaire (adresse serveur)
4. Lancer l'agent

---

##  Contribution

Les contributions sont les bienvenues ! Pour contribuer :

1. Fork le projet
2. Créer une branche (`git checkout -b feature/amelioration`)
3. Commit les changements (`git commit -m 'Ajout fonctionnalité X'`)
4. Push vers la branche (`git push origin feature/amelioration`)
5. Ouvrir une Pull Request

---

##  Licence

Ce projet est sous licence MIT. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

##  Auteurs

- **Votre Nom** - *Développeur principal* - [GitHub](https://github.com/votre-username)

---

##  Contact

Pour toute question ou suggestion :
- Email : votre.email@example.com
- GitHub Issues : [Issues](https://github.com/votre-username/SystemeSupervision/issues)

---

##  Remerciements

- Java Documentation
- Communauté Stack Overflow
- [JFreeChart](http://www.jfree.org/jfreechart/) pour les graphiques

---

##  Roadmap

- [ ] Support de métriques additionnelles (température, réseau)
- [ ] Base de données pour persistance
- [ ] Notifications email/SMS
- [ ] Interface web (REST API)
- [ ] Docker pour déploiement
- [ ] Dashboard Grafana

---

** Si ce projet vous a aidé, n'hésitez pas à lui donner une étoile !**
```

---

##  Fichiers Additionnels Recommandés

### **LICENSE** (Exemple MIT)
```
MIT License

Copyright (c) 2025 Votre Nom

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.