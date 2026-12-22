<p align="center">
  <img src="docs/banner.svg" alt="Widjet — des widgets qui ont du style" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Glance-Widgets-FF6B8B?style=for-the-badge&logo=android&logoColor=white" alt="Jetpack Glance">
</p>

<p align="center">
  ✨ <b>Widjet</b> transforme votre écran d'accueil avec des widgets modernes, beaux et vraiment utiles.<br>
  Météo, agenda, musique, raccourcis, batterie, hydratation, photo et bien plus : 13 widgets personnalisables qui suivent le thème Material You de votre téléphone.
</p>

<p align="center">
  <a href="https://github.com/montecotsacha-hash/Widjet/releases/latest">
    <img src="https://img.shields.io/badge/T%C3%A9l%C3%A9charger_l'APK-v1.2.1-7A2E0B?style=for-the-badge" alt="Télécharger l'APK">
  </a>
</p>

---

## 🆕 Quoi de neuf dans la v1.2.1 ?

Widjet se met maintenant à jour tout seul, directement depuis GitHub, sans quitter l'application. 🚀

- 🔄 **Mises à jour détectées automatiquement** : au démarrage (et toutes les 30 minutes au retour dans l'app), Widjet lit la dernière release GitHub. Si une version plus récente existe, une fenêtre propose de l'installer.
- ⬇️ **Téléchargement intégré** : l'APK se télécharge dans l'application avec une barre de progression, et peut être annulé.
- 📲 **Installation sans quitter Widjet** : Android affiche sa fenêtre de confirmation, puis la mise à jour s'installe. Aucun navigateur, aucun gestionnaire de fichiers.
- 🛡️ **Vérifications de sécurité** : l'APK téléchargé doit être Widjet, avoir une version plus récente et être signé par la même clé que l'application installée.
- 🔎 **Vérification manuelle** : l'onglet Guide montre la version installée (Widjet 1.2.1) et un bouton « Vérifier les mises à jour ».
- 🔐 **APK de release signé** : fini l'APK de debug ! Les releases sont signées avec une vraie clé (schémas v2 + v3), non debuggables et alignées pour les pages de 16 Ko, pour s'installer sur les Android récents (Pixel 8 sous Android 18 bêta compris).

<p align="center">
  <img src="docs/screenshots/mise-a-jour.jpg" width="280" alt="Fenêtre de mise à jour disponible">
</p>

Les atouts de la v1.2.0 restent bien sûr au programme :

- 🧩 **13 widgets** : Météo, Agenda, Musique, Raccourcis, Batterie, Système, Hydratation, Citation, Note, Photo, Recherche, Mois et Dé.
- ⭕ **Filtres ronds** : 13 catégories + « Tous », qui défilent horizontalement. Touchez-en une pour voir le widget en grand.
- 🧱 **Grille en deux colonnes** : des cartes de tailles différentes qui s'animent quand on change de filtre.
- ⚙️ **Réglages complets** pour chaque widget : objectif d'hydratation, note, photo, moteur de recherche, semaine du mois…
- 🌈 **Material You au centre** : les couleurs du téléphone s'appliquent partout, y compris à la barre de navigation.

## 📸 Aperçu de l'application

<table align="center">
  <tr>
    <td align="center"><img src="docs/screenshots/accueil.jpg" width="215" alt="Accueil de Widjet"><br><sub><b>🏠 Widgets</b></sub></td>
    <td align="center"><img src="docs/screenshots/widgets.jpg" width="215" alt="Grille des widgets"><br><sub><b>🧱 La grille en 2 colonnes</b></sub></td>
    <td align="center"><img src="docs/screenshots/material-you.jpg" width="215" alt="Accueil en Material You"><br><sub><b>🌈 Mode Material You</b></sub></td>
    <td align="center"><img src="docs/screenshots/apparence.jpg" width="215" alt="Écran Apparence"><br><sub><b>🎨 Apparence</b></sub></td>
  </tr>
</table>

<table align="center">
  <tr>
    <td align="center"><img src="docs/screenshots/filtre.jpg" width="215" alt="Filtre Agenda"><br><sub><b>⭕ Filtre Agenda</b><br>Aperçu complet + configurer</sub></td>
    <td align="center"><img src="docs/screenshots/config-meteo.jpg" width="215" alt="Configuration du widget Météo"><br><sub><b>🌦️ Configurer la météo</b><br>Ville, unité, aperçu en direct</sub></td>
    <td align="center"><img src="docs/screenshots/config-raccourcis.jpg" width="215" alt="Configuration du widget Raccourcis"><br><sub><b>📲 Configurer les raccourcis</b><br>Actions et applications</sub></td>
    <td align="center"><img src="docs/screenshots/guide.jpg" width="215" alt="Onglet Guide"><br><sub><b>📖 Guide en 3 étapes</b></sub></td>
  </tr>
</table>

## 🆕 Les nouveaux widgets en images

<table align="center">
  <tr>
    <td align="center"><img src="docs/screenshots/filtre-hydratation.jpg" width="215" alt="Filtre Hydratation"><br><sub><b>💧 Filtre Hydratation</b><br>Aperçu complet + configurer</sub></td>
    <td align="center"><img src="docs/screenshots/filtre-de.jpg" width="215" alt="Filtre Dé"><br><sub><b>🎲 Filtre Dé</b><br>Aperçu complet + configurer</sub></td>
    <td align="center"><img src="docs/screenshots/config-photo.jpg" width="215" alt="Configuration du widget Photo"><br><sub><b>🖼️ Configurer la photo</b><br>Sélecteur Android + aperçu</sub></td>
    <td align="center"><img src="docs/screenshots/config-hydratation.jpg" width="215" alt="Configuration du widget Hydratation"><br><sub><b>💧 Configurer l'hydratation</b><br>Objectif et boutons + / −</sub></td>
  </tr>
</table>

## 🪄 Sur votre écran d'accueil

<table align="center">
  <tr>
    <td align="center"><img src="docs/screenshots/ecran-accueil-1.jpg" width="300" alt="Widgets météo et agenda sur l'écran d'accueil"><br><sub><b>🌤️ Météo + 📅 Agenda</b></sub></td>
    <td align="center"><img src="docs/screenshots/ecran-accueil-2.jpg" width="300" alt="Widgets musique et raccourcis sur l'écran d'accueil"><br><sub><b>🎵 Musique + ⚡ Raccourcis</b></sub></td>
  </tr>
</table>

---

## ✨ Les widgets

| Widget | Ce qu'il fait | À retenir |
| :--- | :--- | :--- |
| 🌤️ **Météo** | Température actuelle, ressenti, humidité, prévisions horaires et bouton d'actualisation. | Données réelles Open-Meteo, ville au choix, °C ou °F, illustration animée. |
| 📅 **Agenda** | Vos rendez-vous du jour, navigation entre les jours et titre personnalisé. | Utilise le calendrier Android après autorisation. Sans accès, un aperçu marqué « APERÇU » est affiché. |
| 🎵 **Musique** | Pochette, titre, artiste, lecture/pause, précédent et suivant. | Se connecte à votre lecteur actif. Sans lecture, il affiche « Aucune lecture ». |
| ⚡ **Raccourcis** | Quatre accès rapides vers des applications installées ou des actions intégrées. | Horloge, messages, caméra, internet et bien d'autres, à choisir en un toucher. |
| 🔋 **Batterie** | Niveau de la batterie, état de charge, température et barre de progression. | Se met à jour à l'ouverture de Widjet et à chaque actualisation. Aucune autorisation. |
| 📊 **Système** | Batterie, stockage et mémoire avec trois barres de progression. | Informations lues directement sur le téléphone, sans autorisation. |
| 💧 **Hydratation** | Compteur de verres du jour avec boutons « + » et « − » sur le widget. | Objectif de 4 à 16 verres, remise à zéro automatique chaque jour. |
| 💬 **Citation** | Une citation française inspirante, avec ou sans l'auteur. | 20 citations au choix, bouton « Autre » pour en découvrir une nouvelle. |
| 📝 **Note** | Un bloc-notes personnel avec titre et texte sur plusieurs lignes. | Titre (24 caractères) et texte (220 caractères) modifiables depuis Widjet. |
| 🖼️ **Photo** | Votre photo préférée avec une légende, ou en plein cadre. | Image choisie via le sélecteur Android, sans accès à toute la galerie. |
| 🔎 **Recherche** | Un bouton de recherche rapide vers votre moteur favori. | Google, Bing, DuckDuckGo ou Qwant, avec titre personnalisable. |
| 🗓️ **Mois** | Le calendrier du mois en cours, aujourd'hui mis en avant. | Semaine commençant le lundi ou le dimanche, mise à jour chaque mois. |
| 🎲 **Dé** | Un dé interactif de 1 à 6. | Touchez le widget pour relancer le dé. |

## 🧭 Les menus

- 🏠 **Widgets** : la galerie principale avec les filtres ronds (13 widgets) et la grille en deux colonnes. Touchez une carte pour configurer le widget, ou un filtre pour l'agrandir.
- 🎨 **Apparence** : Material You, mode clair / sombre / système et six palettes signature.
- 📖 **Guide** : trois étapes pour ajouter un widget, le détail des autorisations et la section **Mises à jour** (version installée, vérification et téléchargement).
- 🔄 **Gestes fluides** : glissez horizontalement entre les onglets et faites défiler la galerie en douceur.

## 🎨 Material You

- 🌈 **Thème dynamique** : les couleurs viennent du fond d'écran et du thème Android.
- 🎨 **Palettes signature** : six ambiances prêtes à l'emploi si vous désactivez Material You.
- 🌙 **Clair, sombre ou système** : Widjet s'adapte à votre téléphone.
- 🔋 **Économe en énergie** : cache météo de 30 minutes, mise à jour intelligente toutes les heures, report si la batterie est faible ou en économie d'énergie.
- 🎞️ **Animations respectueuses** : les animations continues s'arrêtent si les animations système sont désactivées.

---

## 📲 Installation

1. ⬇️ Ouvrez la page des [**Releases**](https://github.com/montecotsacha-hash/Widjet/releases/latest).
2. 📦 Téléchargez le fichier **`Widjet-v1.2.1.apk`**.
3. 📱 Ouvrez le fichier sur votre téléphone Android et autorisez l'installation depuis cette source si Android le demande.
4. 🚀 Lancez **Widjet**, choisissez un widget, configurez-le, puis touchez **« Ajouter à l'écran d'accueil »**.

> 💡 Android 8.0 (API 26) ou plus récent est nécessaire.
> Les releases sont signées en release (v2 + v3) pour l'installation directe, pas pour le Play Store.
> Après cette première installation de la v1.2.1, les versions suivantes se mettent à jour toutes seules depuis l'application.
> Sur Android récent, si le téléphone demande l'autorisation d'installer des applications inconnues, choisissez « Autoriser » ou « Seulement cette fois » pour l'application qui ouvre le fichier (Chrome, Fichiers…).

## 🔐 Autorisations

| Autorisation | Pourquoi ? |
| :--- | :--- |
| 🌐 **Internet** | Récupérer la météo réelle et les images de pochette. |
| 📅 **Calendrier** | Lire uniquement les événements à venir pour le widget Agenda. |
| 🔔 **Accès aux notifications** | Lire les commandes du lecteur musique actif. Aucune notification n'est conservée. |
| 📦 **Installer des applications inconnues** | Installer les mises à jour de Widjet téléchargées depuis GitHub. Android demande votre accord avant chaque première installation. |

Vous pouvez refuser ces autorisations : les widgets concernés utilisent alors un aperçu ou masquent les informations indisponibles.

> 🖼️ Le widget **Photo** passe par le sélecteur de photos d'Android : Widjet n'accède qu'à l'image que vous choisissez, sans demander l'accès à toute la galerie.

---

## 🛠️ Technologies

- 🧩 **Kotlin 2.0** + **Jetpack Compose** (Material 3)
- 🧱 **Jetpack Glance 1.1** pour les widgets d'écran d'accueil
- 🎨 **Material You** dynamique + palettes personnalisées
- 🌦️ **Open-Meteo** (aucune clé API)
- 💾 **DataStore** pour les préférences
- 🔄 **WorkManager** pour les mises à jour intelligentes

## 🚀 Compiler le projet

```bash
git clone https://github.com/montecotsacha-hash/Widjet.git
cd Widjet
./gradlew assembleDebug
```

L'APK de debug est généré dans `app/build/outputs/apk/debug/app-debug.apk`.
Pour l'APK de release (celui publié) : `./gradlew assembleRelease`, puis `app/build/outputs/apk/release/app-release.apk`.
Il faut **JDK 17** et le **SDK Android 35**.

> 🔐 Les releases officielles sont signées avec la clé locale `keystore/widjet-release.jks` (et ses mots de passe dans `keystore.properties`, tous deux ignorés par Git). Gardez-les précieusement : c'est cette même clé qui permet aux mises à jour de s'installer par-dessus l'application existante.

## 🗂️ Structure du projet

```text
Widjet/
├── app/
│   └── src/main/
│       ├── java/com/widjet/app/
│       │   ├── core/          # Modèles et thème
│       │   ├── data/          # Météo, agenda, musique, système, citations, préférences, mises à jour
│       │   ├── ui/            # Accueil, apparence, guide, configuration
│       │   │   └── components/# Aperçus et éléments d'interface
│       │   ├── widgets/       # Les 13 widgets Glance (dont extra/ pour les 9 nouveaux)
│       │   └── work/          # Mises à jour en arrière-plan
│       └── res/               # Icônes, animations, aperçus launcher
├── docs/                      # Captures et bannière du dépôt
└── README.md
```

## 🎯 Direction artistique

L'interface de Widjet s'inspire de **Newthing Widjets Pro** : menus simples, barre de navigation en bas, animations de défilement fluides, thème **Material You** et simplicité avant tout. Les widgets et le code restent propres à Widjet.

## 📦 Releases

Chaque version importante du projet a sa release GitHub avec l'APK joint.

| Version | Date | Points forts |
| :--- | :--- | :--- |
| 🆕 **v1.2.1** | 22 décembre 2026 | Mises à jour automatiques depuis GitHub : détection au démarrage, téléchargement avec progression, installation sans quitter l'app, vérification de signature. APK signé en release (v2 + v3), non debuggable. |
| 🎉 **v1.2.0** | 22 décembre 2026 | Neuf nouveaux widgets : batterie, système, hydratation, citation, note, photo, recherche, mois et dé. 13 widgets au total, filtres défilants, interactions directes. |
| 🎨 **v1.1.0** | 22 décembre 2026 | Interface inspirée de Newthing Widjets Pro : barre de navigation à 3 onglets, filtres ronds, grille en 2 colonnes, onglet Guide, Material You. |
| 🎉 **v1.0.0** | 22 décembre 2026 | Première version complète : météo, agenda, musique, raccourcis, Material You, palettes, APK. |

---

<p align="center">
  Fait avec ❤️ pour Android.<br>
  <sub>Widjet · Votre écran, réinventé ✨</sub>
</p>
