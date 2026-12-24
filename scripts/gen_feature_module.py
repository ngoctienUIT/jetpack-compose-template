#!/usr/bin/env python3
"""Generate a feature module that is already wired into the app."""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent / "brand_lib"))

from utils import RESERVED_WORDS, resolve_brand_config, sort_imports  # noqa: E402

# __NAME__ = OrderHistory, __SNAKE__ = order_history, __SLUG__ = order-history,
# __TITLE__ = Order History, __APP__ = application id, __PACKAGE__ = package of the feature.
MODULE_FILES = {
    "build.gradle.kts": """plugins {
    id("template.android.feature")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "__PACKAGE__"
}

dependencies {
    implementation(project(":core:network"))
}
""",
    "src/main/res/values/strings.xml": """<resources>
    <string name="__SNAKE___title">__TITLE__</string>
    <string name="__SNAKE___empty">Nothing here yet.</string>
</resources>
""",
    "src/main/res/values-vi/strings.xml": """<resources>
    <string name="__SNAKE___title">__TITLE__</string>
    <string name="__SNAKE___empty">Chưa có dữ liệu.</string>
</resources>
""",
}

SOURCES = {
    "__NAME__Contract.kt": """package __PACKAGE__

import __APP__.core.designsystem.component.state.AppContentState
import __PACKAGE__.domain.__NAME__Item

data class __NAME__UiState(
    val content: AppContentState<List<__NAME__Item>> = AppContentState.Loading,
)

sealed interface __NAME__Intent {
    data object RetryClicked : __NAME__Intent
}
""",
    "__NAME__ViewModel.kt": """package __PACKAGE__

import androidx.lifecycle.viewModelScope
import __APP__.core.common.architecture.BaseViewModel
import __APP__.core.designsystem.component.state.AppContentState
import __APP__.core.network.result.handleResult
import __PACKAGE__.domain.usecase.Get__NAME__ItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Has no one-time effects yet. When it needs one, replace `Nothing` with a `__NAME__Effect`. */
@HiltViewModel
class __NAME__ViewModel @Inject constructor(
    private val get__NAME__ItemsUseCase: Get__NAME__ItemsUseCase,
) : BaseViewModel<__NAME__UiState, __NAME__Intent, Nothing>(__NAME__UiState()) {

    init {
        load()
    }

    override fun onIntent(intent: __NAME__Intent) {
        when (intent) {
            __NAME__Intent.RetryClicked -> if (currentState.content != AppContentState.Loading) load()
        }
    }

    private fun load() {
        reduce { copy(content = AppContentState.Loading) }
        viewModelScope.launch {
            get__NAME__ItemsUseCase().handleResult(
                onSuccess = { items ->
                    val content = if (items.isEmpty()) AppContentState.Empty else AppContentState.Content(items)
                    reduce { copy(content = content) }
                },
                onError = { message -> reduce { copy(content = AppContentState.Error(message)) } },
            )
        }
    }
}
""",
    "__NAME__Screen.kt": """package __PACKAGE__

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import __APP__.core.designsystem.component.button.AppOutlinedButton
import __APP__.core.designsystem.component.button.AppTextButton
import __APP__.core.designsystem.component.network.resolveApiErrorMessage
import __APP__.core.designsystem.component.state.AppContentState
import __APP__.core.designsystem.theme.AppTheme
import __APP__.core.navigation.LocalAppNavigator
import __PACKAGE__.domain.__NAME__Item
import __APP__.core.designsystem.R as DesignsystemR

@Composable
fun __NAME__Screen(
    viewModel: __NAME__ViewModel = hiltViewModel(),
) {
    val navigator = LocalAppNavigator.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    __NAME__Content(state = state, onIntent = viewModel::onIntent, onBack = navigator::pop)
}

@Composable
private fun __NAME__Content(
    state: __NAME__UiState,
    onIntent: (__NAME__Intent) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppTextButton(text = stringResource(DesignsystemR.string.action_back), onClick = onBack)
        Text(
            text = stringResource(R.string.__SNAKE___title),
            style = MaterialTheme.typography.headlineMedium,
        )
        when (val content = state.content) {
            AppContentState.Loading -> CircularProgressIndicator()

            AppContentState.Empty -> Text(text = stringResource(R.string.__SNAKE___empty))

            is AppContentState.Error -> {
                Text(
                    text = resolveApiErrorMessage(content.message),
                    color = MaterialTheme.colorScheme.error,
                )
                AppOutlinedButton(
                    text = stringResource(DesignsystemR.string.action_retry),
                    onClick = { onIntent(__NAME__Intent.RetryClicked) },
                )
            }

            is AppContentState.Content -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(content.value, key = { it.id }) { item ->
                    Text(text = item.title, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun __NAME__Preview() {
    AppTheme {
        __NAME__Content(
            state = __NAME__UiState(AppContentState.Content(listOf(__NAME__Item(id = "1", title = "Sample")))),
            onIntent = {},
            onBack = {},
        )
    }
}
""",
    "domain/__NAME__Item.kt": """package __PACKAGE__.domain

data class __NAME__Item(
    val id: String,
    val title: String,
)
""",
    "domain/repository/__NAME__Repository.kt": """package __PACKAGE__.domain.repository

import __APP__.core.network.result.ApiResult
import __PACKAGE__.domain.__NAME__Item

interface __NAME__Repository {
    suspend fun getItems(): ApiResult<List<__NAME__Item>>
}
""",
    "domain/usecase/Get__NAME__ItemsUseCase.kt": """package __PACKAGE__.domain.usecase

import __APP__.core.network.result.ApiResult
import __PACKAGE__.domain.__NAME__Item
import __PACKAGE__.domain.repository.__NAME__Repository
import javax.inject.Inject

class Get__NAME__ItemsUseCase @Inject constructor(
    private val repository: __NAME__Repository,
) {
    suspend operator fun invoke(): ApiResult<List<__NAME__Item>> = repository.getItems()
}
""",
    "data/__NAME__RepositoryImpl.kt": """package __PACKAGE__.data

import __APP__.core.network.NetworkManager
import __APP__.core.network.result.ApiResult
import __PACKAGE__.data.remote.__NAME__ApiService
import __PACKAGE__.data.remote.mapper.toDomain
import __PACKAGE__.domain.__NAME__Item
import __PACKAGE__.domain.repository.__NAME__Repository
import javax.inject.Inject

class __NAME__RepositoryImpl @Inject constructor(
    private val networkManager: NetworkManager,
    private val apiService: __NAME__ApiService,
) : __NAME__Repository {

    override suspend fun getItems(): ApiResult<List<__NAME__Item>> =
        networkManager.safeApiCall { apiService.getItems().map { it.toDomain() } }
}
""",
    "data/remote/__NAME__ApiService.kt": """package __PACKAGE__.data.remote

import __PACKAGE__.data.remote.dto.__NAME__ItemDto
import retrofit2.http.GET

interface __NAME__ApiService {

    // Sample path. Point it at this feature's real endpoint.
    @GET("__SLUG__")
    suspend fun getItems(): List<__NAME__ItemDto>
}
""",
    "data/remote/dto/__NAME__ItemDto.kt": """package __PACKAGE__.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class __NAME__ItemDto(
    val id: String,
    val title: String,
)
""",
    "data/remote/mapper/__NAME__ItemMapper.kt": """package __PACKAGE__.data.remote.mapper

import __PACKAGE__.data.remote.dto.__NAME__ItemDto
import __PACKAGE__.domain.__NAME__Item

fun __NAME__ItemDto.toDomain(): __NAME__Item = __NAME__Item(id = id, title = title)
""",
    "di/__NAME__Module.kt": """package __PACKAGE__.di

import __APP__.core.navigation.NavEntryInstaller
import __APP__.core.navigation.__NAME__Route
import __APP__.core.network.di.AuthenticatedRetrofit
import __PACKAGE__.__NAME__Screen
import __PACKAGE__.data.__NAME__RepositoryImpl
import __PACKAGE__.data.remote.__NAME__ApiService
import __PACKAGE__.domain.repository.__NAME__Repository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class __NAME__Module {

    @Binds
    @Singleton
    abstract fun bind__NAME__Repository(impl: __NAME__RepositoryImpl): __NAME__Repository

    companion object {
        @Provides
        @Singleton
        fun provide__NAME__ApiService(@AuthenticatedRetrofit retrofit: Retrofit): __NAME__ApiService =
            retrofit.create(__NAME__ApiService::class.java)

        @Provides
        @IntoSet
        fun provide__NAME__Entries(): NavEntryInstaller = {
            entry<__NAME__Route> { __NAME__Screen() }
        }
    }
}
""",
}

TEST = """package __PACKAGE__

import __APP__.core.common.error.ApiUiErrors
import __APP__.core.designsystem.component.state.AppContentState
import __APP__.core.network.result.ApiResult
import __APP__.core.testing.MainDispatcherRule
import __PACKAGE__.domain.__NAME__Item
import __PACKAGE__.domain.repository.__NAME__Repository
import __PACKAGE__.domain.usecase.Get__NAME__ItemsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class __NAME__ViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private var response: ApiResult<List<__NAME__Item>> = ApiResult.Success(emptyList())
    private val repository = object : __NAME__Repository {
        override suspend fun getItems() = response
    }

    @Test
    fun showsItems() = runTest {
        val items = listOf(__NAME__Item(id = "1", title = "First"))
        response = ApiResult.Success(items)
        val viewModel = __NAME__ViewModel(Get__NAME__ItemsUseCase(repository))
        advanceUntilIdle()

        assertEquals(AppContentState.Content(items), viewModel.uiState.value.content)
    }

    @Test
    fun retryAfterFailureLoadsAgain() = runTest {
        response = ApiResult.NetworkError("offline")
        val viewModel = __NAME__ViewModel(Get__NAME__ItemsUseCase(repository))
        advanceUntilIdle()
        assertEquals(AppContentState.Error(ApiUiErrors.NETWORK), viewModel.uiState.value.content)

        response = ApiResult.Success(emptyList())
        viewModel.onIntent(__NAME__Intent.RetryClicked)
        advanceUntilIdle()

        assertEquals(AppContentState.Empty, viewModel.uiState.value.content)
    }
}
"""

ROUTE = """package __APP__.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object __NAME__Route : NavKey
"""


def pascal_case(value: str) -> str:
    words = re.sub(r"([a-z0-9])([A-Z])", r"\1 \2", value).replace("_", " ").replace("-", " ").split()
    result = "".join(word[0].upper() + word[1:] for word in words)
    if not re.fullmatch(r"[A-Z][A-Za-z0-9]*", result):
        raise argparse.ArgumentTypeError(f"'{value}' must start with a letter and contain only letters and digits")
    return result


def kebab_case(pascal: str) -> str:
    return re.sub(r"(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])", "-", pascal).lower()


def generate(root: Path, raw_name: str) -> Path:
    name = pascal_case(raw_name)
    slug = kebab_case(name)
    package_slug = slug.replace("-", "")
    # Git ignores feature/build, and "Base" would generate a class that extends itself.
    if package_slug in RESERVED_WORDS | {"base", "build"}:
        raise argparse.ArgumentTypeError(f"'{raw_name}' is reserved; pick another name")

    application_id = resolve_brand_config(root)["application_id"]
    package = f"{application_id}.feature.{package_slug}"
    module_dir = root / "feature" / slug
    routes_dir = root / "core/navigation/src/main/java" / Path(*application_id.split(".")) / "core/navigation"
    app_build, settings = root / "app/build.gradle.kts", root / "settings.gradle.kts"

    # Check everything before writing, so a refusal never leaves half a feature behind.
    if module_dir.exists():
        raise FileExistsError(f"{module_dir.relative_to(root)} already exists")
    for source in routes_dir.glob("*.kt"):
        if re.search(rf"\b(class|object) {name}Route\b", source.read_text(encoding="utf-8")):
            raise FileExistsError(f"{name}Route already exists in {source.relative_to(root)}")
    app_source = app_build.read_text(encoding="utf-8")
    registered = list(re.finditer(r'(?m)^    implementation\(project\(":feature:[^"]+"\)\)\n', app_source))
    if not registered:
        raise ValueError('app/build.gradle.kts has no implementation(project(":feature:...")) line to add to')

    tokens = {
        "__NAME__": name,
        "__SNAKE__": slug.replace("-", "_"),
        "__SLUG__": slug,
        "__TITLE__": slug.replace("-", " ").title(),
        "__APP__": application_id,
        "__PACKAGE__": package,
    }

    def render(text: str) -> str:
        for token, value in tokens.items():
            text = text.replace(token, value)
        return text

    package_path = Path(*package.split("."))
    files = {module_dir / path: text for path, text in MODULE_FILES.items()}
    files |= {module_dir / "src/main/java" / package_path / path: text for path, text in SOURCES.items()}
    files[module_dir / "src/test/java" / package_path / "__NAME__ViewModelTest.kt"] = TEST
    files[routes_dir / "__NAME__Route.kt"] = ROUTE
    for path, text in files.items():
        target = Path(render(str(path)))
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(sort_imports(render(text)), encoding="utf-8")

    end = registered[-1].end()
    line = f'    implementation(project(":feature:{slug}"))\n'
    app_build.write_text(app_source[:end] + line + app_source[end:], encoding="utf-8")
    settings.write_text(
        f'{settings.read_text(encoding="utf-8").rstrip()}\ninclude(":feature:{slug}")\n',
        encoding="utf-8",
    )
    return module_dir


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("name", help='for example "OrderHistory"')
    args = parser.parse_args(argv)
    root = Path(__file__).resolve().parents[1]
    try:
        module = generate(root, args.name)
    except (argparse.ArgumentTypeError, FileExistsError, FileNotFoundError, ValueError) as error:
        print(f"ERROR: {error}", file=sys.stderr)
        return 2
    name = pascal_case(args.name)
    print(f"Created {module.relative_to(root)} and added it to the app.")
    print(f"Open it with navigator.navigate({name}Route). Next: set the endpoint in {name}ApiService.kt.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
