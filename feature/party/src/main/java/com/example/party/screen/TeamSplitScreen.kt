package com.example.party.screen

import com.example.designsystem.component.centeredMaxWidth
import com.example.designsystem.component.AdaptiveDefaults
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.designsystem.component.CartoonButton
import com.example.designsystem.component.CartoonIconButton
import com.example.designsystem.component.CartoonSurface
import com.example.designsystem.component.cartoonCard
import com.example.designsystem.theme.SpinWheelTheme
import com.example.designsystem.theme.cartoonCardColors
import com.example.designsystem.theme.cartoonInk
import com.example.designsystem.theme.cartoonMint
import com.example.designsystem.theme.cartoonSun
import com.example.party.R
import com.example.party.logic.splitIntoTeams
import com.example.ui.component.NavigationBackButtonWithNoEffect
import com.example.ui.component.NavigationTopBarTitle

private const val MIN_TEAMS = 2
private const val MAX_TEAMS = 6

@Composable
fun TeamSplitScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // ArrayList is Bundle-saveable, so the player list survives rotation / process death.
    var players by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var teamCount by rememberSaveable { mutableIntStateOf(MIN_TEAMS) }
    var teams by rememberSaveable { mutableStateOf<ArrayList<ArrayList<String>>?>(null) }

    TeamSplitContent(
        players = players,
        teamCount = teamCount,
        teams = teams,
        onAddPlayer = { name ->
            val trimmed = name.trim()
            if (trimmed.isNotEmpty()) {
                players = ArrayList(players + trimmed)
                teams = null
            }
        },
        onRemovePlayer = { index ->
            players = ArrayList(players.filterIndexed { i, _ -> i != index })
            teams = null
        },
        onTeamCountChange = {
            teamCount = it.coerceIn(MIN_TEAMS, MAX_TEAMS)
            teams = null
        },
        onSplit = {
            teams = ArrayList(splitIntoTeams(players, teamCount).map { ArrayList(it) })
        },
        onEditPlayers = { teams = null },
        navigateBack = navigateBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeamSplitContent(
    players: List<String>,
    teamCount: Int,
    teams: List<List<String>>?,
    onAddPlayer: (String) -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onTeamCountChange: (Int) -> Unit,
    onSplit: () -> Unit,
    onEditPlayers: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .centeredMaxWidth(if (teams == null) AdaptiveDefaults.FormMaxWidth else AdaptiveDefaults.GridMaxWidth)
            .padding(horizontal = 16.dp),
    ) {
        NavigationTopBarTitle(
            navigationButton = { NavigationBackButtonWithNoEffect(onClick = navigateBack) },
            titleContent = { Text(stringResource(R.string.team_split)) },
        )

        if (teams == null) {
            // ---- Setup: players + number of teams ----
            var input by rememberSaveable { mutableStateOf("") }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.player_name_hint)) },
                    shape = MaterialTheme.shapes.medium,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        onAddPlayer(input)
                        input = ""
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = cartoonInk,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                CartoonIconButton(
                    onClick = {
                        onAddPlayer(input)
                        input = ""
                    },
                    color = cartoonMint,
                    size = 52.dp,
                ) {
                    Text("+", style = MaterialTheme.typography.headlineSmall)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                stringResource(R.string.players_count, players.size),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                players.forEachIndexed { index, name ->
                    PlayerChip(
                        name = name,
                        onRemove = { onRemovePlayer(index) },
                    )
                }
                if (players.isEmpty()) {
                    Text(
                        stringResource(R.string.no_players_yet),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.number_of_teams),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                CartoonIconButton(
                    onClick = { onTeamCountChange(teamCount - 1) },
                    enabled = teamCount > MIN_TEAMS,
                    size = 44.dp,
                ) { Text("-", style = MaterialTheme.typography.titleLarge) }
                Text(
                    teamCount.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                CartoonIconButton(
                    onClick = { onTeamCountChange(teamCount + 1) },
                    enabled = teamCount < MAX_TEAMS,
                    size = 44.dp,
                ) { Text("+", style = MaterialTheme.typography.titleLarge) }
            }

            Spacer(modifier = Modifier.height(20.dp))
            CartoonButton(
                onClick = onSplit,
                enabled = players.size >= teamCount,
                color = cartoonSun,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp, end = 4.dp)
                    .height(60.dp),
            ) {
                Text(
                    if (players.size >= teamCount) stringResource(R.string.split_teams)
                    else stringResource(R.string.need_more_players, teamCount),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            }
        } else {
            // ---- Result: one colored card per team ----
            // Teams side by side on landscape / tablets, stacked on phones.
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 280.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                itemsIndexed(teams) { index, team ->
                        CartoonSurface(
                            onClick = null,
                            color = cartoonCardColors[index % cartoonCardColors.size],
                            shape = MaterialTheme.shapes.extraLarge,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    stringResource(R.string.team_number, index + 1),
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    team.forEach { PlayerChip(name = it, onRemove = null) }
                                }
                            }
                        }
                }
            }

            Row(
                modifier = Modifier
                    .centeredMaxWidth()
                    .padding(bottom = 24.dp, end = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CartoonButton(
                    onClick = onEditPlayers,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(1f),
                ) { Text(stringResource(R.string.edit_players)) }
                CartoonButton(
                    onClick = onSplit,
                    color = cartoonSun,
                    modifier = Modifier.weight(1f),
                ) { Text(stringResource(R.string.reshuffle)) }
            }
        }
    }
}

@Composable
private fun PlayerChip(
    name: String,
    onRemove: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .cartoonCard(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                shadowOffset = 0.dp,
                borderWidth = 2.dp,
            )
            .padding(start = 14.dp, end = if (onRemove != null) 6.dp else 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(name, style = MaterialTheme.typography.bodyLarge)
        if (onRemove != null) {
            Spacer(modifier = Modifier.width(6.dp))
            CartoonIconButton(
                onClick = onRemove,
                size = 24.dp,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text("×", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Preview
@Composable
private fun TeamSplitPreview() {
    SpinWheelTheme {
        TeamSplitContent(
            players = listOf("An", "Binh", "Chi", "Dung", "Em"),
            teamCount = 2,
            teams = null,
            onAddPlayer = {},
            onRemovePlayer = {},
            onTeamCountChange = {},
            onSplit = {},
            onEditPlayers = {},
            navigateBack = {},
        )
    }
}
