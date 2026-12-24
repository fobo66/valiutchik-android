/*
 *    Copyright 2026 Andrey Mukamolov
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package fobo66.valiutchik.core.model.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import fobo66.valiutchik.core.entities.OpenSourceLicensesItem
import fobo66.valiutchik.core.model.datasource.AssetsDataSource
import fobo66.valiutchik.core.model.datasource.LicensesDataSource

@ContributesBinding(AppScope::class)
@Inject
class LicensesRepositoryImpl(
    private val assetsDataSource: AssetsDataSource,
    private val licensesDataSource: LicensesDataSource
) : LicensesRepository {

    override fun loadLicenses(): List<OpenSourceLicensesItem> = assetsDataSource.loadFile(
        "open_source_licenses.json"
    ).use { licensesFile ->
        return licensesDataSource.decodeLicenses(licensesFile)
            ?.map {
                    (
                        val uniqueId,
                        val artifactVersion,
                        val name,
                        val description,
                        val website,
                        val developers,
                        val licenses
                    )
                ->
                OpenSourceLicensesItem(
                    dependency = uniqueId,
                    description = description,
                    developers = developers.mapNotNull { it.name },
                    licenses = licenses.map { it.name },
                    project = name,
                    url = website,
                    version = artifactVersion.orEmpty()
                )
            } ?: emptyList()
    }
}
