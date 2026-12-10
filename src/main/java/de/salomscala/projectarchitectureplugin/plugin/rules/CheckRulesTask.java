/*******************************************************************************
 * Copyright  2026 Marius Schultchen
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License. You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *******************************************************************************/
package de.salomscala.projectarchitectureplugin.plugin.rules;

import java.util.List;

import org.gradle.api.DefaultTask;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

/**
 * Task for checking the actual build dependencies against the defined rules.
 */
@DisableCachingByDefault(because = "This verification task has no outputs")
public abstract class CheckRulesTask extends DefaultTask {

    /**
     * Returns the forbidden dependency descriptions calculated during configuration.
     *
     * @return Descriptions of violations, or an empty list.
     */
    @Input
    public abstract ListProperty<String> getViolations();

    /**
     * Fails the task if the project dependencies violate the architecture rules.
     */
    @TaskAction
    public void checkRules() {
        final List<String> violations = this.getViolations().get();
        if (!violations.isEmpty()) {
            throw new ForbiddenDependencyException(violations);
        }
    }
}
