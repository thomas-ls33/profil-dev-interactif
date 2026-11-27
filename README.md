# Profil développeur – version Compose UI

## Description

Application Android en Jetpack Compose qui présente le profil d'un développeur Android junior
en recherche d'alternance. L'écran affiche un en-tête avec un avatar, le nom, le rôle et la disponibilité.
Viennent ensuite une courte présentation, les compétences, les projets réalisés et une zone de contact
avec deux actions : « Contacter » et « CV ».

Toutes les données sont locales et écrites directement en Kotlin (`data/Profile.kt`).
L'application n'utilise ni API, ni base de données, ni ViewModel, ni navigation.

## Capture d'écran

| Thème clair | Thème sombre |
|---|---|
| ![Thème clair](screenshots/light.png) | ![Thème sombre](screenshots/dark.png) |

## Composants Compose utilisés

| Composant | Utilisation |
|---|---|
| `Text` | Nom, rôle, description, titres de section, contenu des cartes |
| `Button` / `OutlinedButton` | Actions « Contacter » et « CV » (`ContactSection`) |
| `Icon` | Icônes des titres de section, des champs et des boutons |
| `Image` | Avatar placeholder (`AvatarWithBadge`) |
| `Card` | `SkillCard`, `ProjectCard`, `ContactSection` |
| `OutlinedTextField` (lecture seule) | Email et localisation (`ReadOnlyInfoField`) |

## Layouts utilisés

- **Column** : structure verticale de l'en-tête, des cartes et de la zone de contact.
- **Row** : titre de section + icône, titre de projet + période, boutons côte à côte.
- **Box** : avatar circulaire avec un badge de disponibilité superposé en bas à droite.
- **Spacer** : espacements entre les éléments.
- **Surface** : fond de l'en-tête (`primaryContainer`), badge et étiquette de disponibilité.
- **Scaffold** : gère les marges système (edge-to-edge).

## Listes : LazyColumn et LazyRow

- L'écran entier est une **`LazyColumn`** (`ProfileScreen`). Chaque section est un `item { }`.
  Les projets sont affichés avec `items(profile.projects, key = { it.title })`. Chaque élément
  est rendu par le composable réutilisable **`ProjectCard`**. Seuls les éléments visibles sont composés,
  et l'écran défile naturellement.
- Les compétences sont affichées dans une **`LazyRow`** horizontale imbriquée dans la LazyColumn,
  avec le composable réutilisable **`SkillCard`** (nom et niveau).

Les clés (`key`) permettent à Compose d'identifier chaque élément de manière stable.

## Choix de thème (Material Design 3)

- **`colorScheme`** : palette personnalisée dans `ui/theme/Color.kt` et `Theme.kt`.
  - primaire bleu indigo : identité, nom, rôle, bouton principal ;
  - secondaire sarcelle : compétences et badge « disponible » ;
  - tertiaire ambre : étiquette de disponibilité.

  Chaque couleur a sa version claire et sa version sombre (`lightColorScheme` / `darkColorScheme`).
  Les couleurs dynamiques d'Android 12+ sont désactivées par défaut pour garder une identité
  visuelle cohérente sur tous les appareils.
- **`typography`** : styles définis dans `Type.kt` (titres en gras, corps aéré) et utilisés partout
  via `MaterialTheme.typography`, sans taille codée en dur dans les écrans.
- **`shapes`** : `Shape.kt` définit des coins arrondis progressifs : `small` pour les champs et
  étiquettes, `medium` pour les cartes, `large` pour l'en-tête et le contact.
- **Clair / sombre** : `ProfilTheme` suit `isSystemInDarkTheme()`. Les previews
  `ProfileScreenLightPreview` et `ProfileScreenDarkPreview` montrent les deux rendus.

## Previews

- `ProfileScreenLightPreview` : écran complet, thème clair
- `ProfileScreenDarkPreview` : écran complet, thème sombre
- `ProfileScreenFullStackPreview` : autre profil (full-stack, indisponible)
- `SkillCardPreview`, `ProjectCardPreview` : composants isolés

## Quelles notions du chapitre Compose UI avez-vous réutilisées dans cette application ?

J'ai réutilisé les **composants fondamentaux** : `Text`, `Button`, `Icon`, `Image`, `Card` et
`OutlinedTextField` en lecture seule. J'ai aussi utilisé les **layouts** `Column`, `Row`, `Box`
(avatar + badge superposé), `Spacer` et `Surface`. Les **listes modernes** sont présentes avec une
`LazyColumn` pour l'écran et une `LazyRow` pour les compétences. Chaque élément y est rendu par une
**carte réutilisable** (`SkillCard`, `ProjectCard`). Enfin, j'ai appliqué **Material Design 3** avec un
`colorScheme`, une `typography` et des `shapes` personnalisés, en **thème clair et sombre**. Les
composables restent paramétrés, reçoivent un `modifier` et des callbacks, et sont vérifiés par
des previews.
