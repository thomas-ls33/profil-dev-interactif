package com.example.profil.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profil.R
import com.example.profil.data.DeveloperProfile
import com.example.profil.data.thomasProfile
import com.example.profil.ui.components.ContactSection
import com.example.profil.ui.components.ProfileHeader
import com.example.profil.ui.components.ProjectCard
import com.example.profil.ui.components.ProjectFilterBar
import com.example.profil.ui.components.ProjectSearchField
import com.example.profil.ui.components.SectionTitle
import com.example.profil.ui.components.SkillCard
import com.example.profil.ui.theme.ProfilTheme

/** Écran principal stateless : il affiche [uiState] et remonte les actions par callbacks. */
@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    uiState: ProfileUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleFavoriteFilter: () -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onContactClick: () -> Unit,
    onDownloadCvClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp)
) {
    // Une seule LazyColumn pour tout l'écran : les projets sont des items, le reste des sections.
    // Chaque item a une clé stable, car sa position change quand la liste est filtrée.
    LazyColumn(
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "header") {
            ProfileHeader(
                name = profile.name,
                role = profile.role,
                availability = profile.availability,
                isAvailable = profile.isAvailable
            )
        }

        item(key = "description") {
            Text(
                text = profile.description,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        item(key = "skills-title") {
            SectionTitle(title = "Compétences", icon = R.drawable.ic_code)
        }

        item(key = "skills") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(profile.skills, key = { it.name }) { skill ->
                    SkillCard(skill = skill)
                }
            }
        }

        item(key = "projects-title") {
            SectionTitle(title = "Projets", icon = R.drawable.ic_code)
        }

        item(key = "search") {
            ProjectSearchField(query = uiState.searchQuery, onQueryChange = onSearchQueryChange)
        }

        item(key = "filter") {
            ProjectFilterBar(
                showOnlyFavorites = uiState.showOnlyFavorites,
                onToggleFavoriteFilter = onToggleFavoriteFilter,
                visibleCount = uiState.projects.size
            )
        }

        if (uiState.projects.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = "Aucun projet ne correspond à votre sélection.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        items(uiState.projects, key = { it.id }) { project ->
            ProjectCard(
                project = project,
                isFavorite = project.id in uiState.favoriteProjectIds,
                onFavoriteClick = { onFavoriteClick(project.id) }
            )
        }

        item(key = "contact-title") {
            SectionTitle(title = "Contact", icon = R.drawable.ic_email)
        }

        item(key = "contact") {
            ContactSection(
                email = profile.email,
                location = profile.location,
                availability = profile.availability,
                onContactClick = onContactClick,
                onDownloadCvClick = onDownloadCvClick
            )
        }
    }
}

@Preview(showBackground = true, name = "Tous les projets, aucun favori", heightDp = 1600)
@Composable
fun ProfileScreenDefaultPreview() {
    ProfileScreenPreviewContent(
        uiState = ProfileUiState(projects = thomasProfile.projects),
        darkTheme = false
    )
}

@Preview(showBackground = true, name = "Recherche et favoris actifs", heightDp = 1500)
@Composable
fun ProfileScreenFavoritesPreview() {
    ProfileScreenPreviewContent(
        uiState = previewFilteredState(query = "Kotlin", favoriteIds = setOf(1, 2, 3)),
        darkTheme = false
    )
}

@Preview(
    showBackground = true,
    name = "Aucun résultat, sombre",
    heightDp = 1300,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun ProfileScreenEmptyDarkPreview() {
    ProfileScreenPreviewContent(
        uiState = previewFilteredState(query = "Python", favoriteIds = setOf(4)),
        darkTheme = true
    )
}

/** État avec recherche et filtre favoris actifs, construit sans ViewModel. */
private fun previewFilteredState(query: String, favoriteIds: Set<Int>) = ProfileUiState(
    projects = filterProjects(thomasProfile.projects, query, true, favoriteIds),
    searchQuery = query,
    showOnlyFavorites = true,
    favoriteProjectIds = favoriteIds
)

@Composable
private fun ProfileScreenPreviewContent(uiState: ProfileUiState, darkTheme: Boolean) {
    ProfilTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ProfileScreen(
                profile = thomasProfile,
                uiState = uiState,
                onSearchQueryChange = {},
                onToggleFavoriteFilter = {},
                onFavoriteClick = {},
                onContactClick = {},
                onDownloadCvClick = {}
            )
        }
    }
}
