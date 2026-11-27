# Profil développeur interactif

## Description de l'application

Cette application Android, réalisée avec Jetpack Compose et Material Design 3, présente le profil
d'un développeur Android junior sous la forme d'un petit portfolio interactif. Elle affiche son nom,
son rôle, une description, ses compétences, ses projets et une zone de contact.

L'utilisateur peut :

- rechercher un projet par son titre, une technologie, sa description ou son année, sans tenir
  compte des majuscules ni des accents ;
- ajouter un projet aux favoris ou l'en retirer avec l'étoile de sa carte ;
- afficher tous les projets ou uniquement les favoris ;
- voir le nombre de projets affichés, qui suit la recherche et le filtre ;
- afficher ou masquer les informations de contact.

Les données sont locales (`data/Profile.kt`) et l'adresse e-mail est une adresse d'exemple.
Il n'y a pas de persistance : les favoris sont perdus quand l'application est complètement fermée.

## États gérés par l'application

| État | Emplacement | Rôle |
|---|---|---|
| Texte de recherche (`searchQuery`) | `ProfileUiState` | Contenu du champ de recherche |
| Filtre favoris (`showOnlyFavorites`) | `ProfileUiState` | Affiche tous les projets ou seulement les favoris |
| Projets favoris (`favoriteProjectIds`) | `ProfileUiState` | Identifiants des projets favoris |
| Liste affichée (`projects`) | `ProfileUiState` | Projets restants après la recherche et le filtre |
| Informations de contact (`showDetails`) | `ContactSection` | État local : informations visibles ou masquées |

Le nombre de projets affichés n'est pas un état séparé : il vient de `uiState.projects.size`. Il
correspond donc toujours à la liste.

## État local

> Quel état avez-vous conservé directement dans un composable et pourquoi ?

J'ai conservé `showDetails` dans `ContactSection`. Il indique si les informations de contact sont
visibles. C'est un simple détail d'affichage : seul ce composable en a besoin et il ne modifie
aucune donnée. Le placer dans le ViewModel n'apporterait rien.

J'utilise `rememberSaveable` plutôt que `remember` pour conserver sa valeur après une rotation de
l'écran, et aussi quand la zone de contact sort de l'écran dans la `LazyColumn`. J'ai donné à son
item une clé fixe (`key = "contact"`), car sa position change avec le nombre de projets affichés.

## State Hoisting

> Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?

`ProfileScreen` ne crée et ne stocke pas l'état principal de l'écran. Il le reçoit en paramètre :

- les valeurs : `profile` et `uiState` ;
- les actions : `onSearchQueryChange`, `onToggleFavoriteFilter`, `onFavoriteClick`,
  `onContactClick` et `onDownloadCvClick`.

Il ne connaît pas le ViewModel et ne décide pas comment l'état est stocké. Quand l'utilisateur agit,
il appelle seulement le callback correspondant. On peut donc l'utiliser dans les previews avec
n'importe quel état. Le seul état conservé à l'intérieur de l'écran est celui de l'affichage du
contact, dans le composable enfant `ContactSection`.

## ViewModel

> Quel est le rôle de votre ViewModel dans cette application ?

`ProfileViewModel` gère l'état principal de l'écran et la logique qui le modifie. Quand
l'utilisateur écrit une recherche, active le filtre ou touche une étoile, il crée un nouvel état
avec `copy()`, puis recalcule la liste affichée à partir de la liste complète des projets. Cette
liste complète n'est jamais modifiée.

Le ViewModel survit à une rotation de l'écran : la recherche, le filtre et les favoris sont donc
conservés. Il n'utilise aucun composant Compose.

## StateFlow

> Comment l'interface est-elle informée lorsqu'un état change ?

Le ViewModel possède un `MutableStateFlow` privé, `_uiState`, que lui seul peut modifier. Il expose
une version en lecture seule, `uiState`. Dans `ProfileContainer`, `collectAsState()` observe ce flux
et le transforme en état Compose. Quand le ViewModel publie une nouvelle valeur avec `update`,
Compose recompose les parties de l'interface qui lisent la valeur modifiée.

```
L'utilisateur touche une étoile
        ↓ callback onFavoriteClick(id)
ProfileViewModel met à jour _uiState
        ↓ uiState (StateFlow)
ProfileContainer collecte l'état avec collectAsState()
        ↓ paramètre uiState
ProfileScreen affiche le nouvel état
```

## Organisation du code

Les fichiers sont dans `app/src/main/java/com/example/profil/`.

| Élément | Fichier | Rôle |
|---|---|---|
| `ProfileViewModel` | `ui/ProfileViewModel.kt` | Gère l'état principal et les actions |
| `ProfileUiState` | `ui/ProfileUiState.kt` | Classe immuable qui représente l'état de l'écran |
| `filterProjects` | `ui/ProjectFilter.kt` | Applique la recherche et le filtre (ViewModel et previews) |
| `ProfileContainer` | `ui/ProfileContainer.kt` | Récupère le ViewModel, collecte l'état et relie les callbacks |
| `ProfileScreen` | `ui/ProfileScreen.kt` | Écran stateless qui affiche l'état ; contient les previews |
| `ProjectSearchField` | `ui/components/ProfileComponents.kt` | Champ de recherche |
| `ProjectFilterBar` | `ui/components/ProfileComponents.kt` | Filtre favoris et compteur de projets |
| `ProjectCard` | `ui/components/ProfileComponents.kt` | Carte d'un projet avec son bouton favori |
| `ContactSection` | `ui/components/ProfileComponents.kt` | Zone de contact et son état local |
| `Project` | `data/Profile.kt` | Données d'un projet, identifié par son `id` |

## Capture d'écran

| Profil | Projets et favoris | Filtre favoris et contact |
|---|---|---|
| ![Profil](screenshots/profil.png) | ![Projets et favoris](screenshots/favoris.png) | ![Filtre favoris et contact](screenshots/filtre-contact.png) |

## Previews

Les previews de l'écran utilisent directement `ProfileScreen`, sans ViewModel :

| Preview | État présenté |
|---|---|
| `ProfileScreenDefaultPreview` | Recherche vide, tous les projets, aucun favori (clair) |
| `ProfileScreenFavoritesPreview` | Recherche « Kotlin », filtre favoris actif, plusieurs favoris (clair) |
| `ProfileScreenEmptyDarkPreview` | Recherche sans résultat, filtre actif (sombre) |

`SkillCardPreview` et `ProjectCardPreview` montrent des composants isolés.

## Tests

| Fichier | Contenu |
|---|---|
| `ProfileViewModelTest` (5 tests) | État initial, recherche, favoris et filtre dans le ViewModel |
| `ProfileAppTest` (5 tests) | Application complète sur émulateur : affichage, recherche, favoris, compteur, état local et recréation de l'activité |

```bash
./gradlew testDebugUnitTest          # tests unitaires
./gradlew connectedDebugAndroidTest  # tests d'interface (émulateur ou téléphone requis)
```
