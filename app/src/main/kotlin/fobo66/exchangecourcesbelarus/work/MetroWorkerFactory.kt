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

package fobo66.exchangecourcesbelarus.work

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.MapKey
import io.github.aakira.napier.Napier
import kotlin.reflect.KClass

@Inject
class MetroWorkerFactory(
    private val assistedWorkerFactories: Map<
        KClass<out ListenableWorkerAssistedFactory<out ListenableWorker>>,
        () -> ListenableWorkerAssistedFactory<out ListenableWorker>
        >
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {
        Napier.d { "Trying to create worker $workerClassName" }
        val clazz = Class.forName(workerClassName).kotlin
        return assistedWorkerFactories[clazz]?.invoke()?.create(appContext, workerParameters)
    }
}

/**
 * A [MapKey] annotation for binding
 * [manually assisted Worker factories][ListenableWorkerAssistedFactory] in a multibinding map.
 *
 * @property value The factory class used as the key. Defaults to the annotated class when omitted.
 */
@MapKey(implicitClassKey = true)
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.CLASS,
    AnnotationTarget.TYPE
)
@Retention(AnnotationRetention.RUNTIME)
public annotation class WorkerAssistedFactoryKey(
    val value: KClass<out ListenableWorker> = Nothing::class
)
